/*
 * Copyright 2024-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.agentscope.harness.agent.filesystem.local;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Observes POSIX shell descendants for bounded cleanup on Java 8.
 *
 * @author 芋道源码
 */
final class ShellProcessTree {
    private static final Logger log = LoggerFactory.getLogger(ShellProcessTree.class);
    private static final long EXIT_TIMEOUT_MILLIS = 5000;

    private final Process process;
    private final Long rootPid;
    private final Map<Long, ProcessIdentity> children = new LinkedHashMap<>();

    ShellProcessTree(Process process) {
        this.process = process;
        this.rootPid = isPosix() ? pid(process) : null;
    }

    void observe() {
        if (rootPid == null) {
            return;
        }
        Map<Long, ProcessIdentity> current = snapshot();
        children.values().removeIf(child -> !child.matches(current.get(child.pid)));
        Map<Long, List<ProcessIdentity>> byParent = new HashMap<>();
        for (ProcessIdentity entry : current.values()) {
            byParent.computeIfAbsent(entry.parent, ignored -> new ArrayList<>()).add(entry);
        }

        Queue<Long> parents = new ArrayDeque<>();
        if (process.isAlive()) {
            parents.add(rootPid);
        }
        parents.addAll(children.keySet());
        while (!parents.isEmpty()) {
            long parent = parents.remove();
            for (ProcessIdentity child : byParent.getOrDefault(parent, Collections.emptyList())) {
                if (child.pid != rootPid && children.putIfAbsent(child.pid, child) == null) {
                    ProcessIdentity parentEntry = children.get(parent);
                    child.depth = parentEntry == null ? 1 : parentEntry.depth + 1;
                    parents.add(child.pid);
                }
            }
        }
    }

    void terminate() {
        observe();
        List<ProcessIdentity> descendants = new ArrayList<>(children.values());
        descendants.sort(Comparator.comparingInt((ProcessIdentity entry) -> entry.depth).reversed());
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(EXIT_TIMEOUT_MILLIS);
        for (ProcessIdentity child : descendants) {
            terminateChild(child, deadline);
        }
        process.destroyForcibly();
        try {
            process.waitFor(EXIT_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void terminateChild(ProcessIdentity child, long deadline) {
        if (child.pid <= 1 || !child.matches(snapshot().get(child.pid))) {
            return;
        }
        try {
            Process kill = new ProcessBuilder("/bin/kill", "-KILL", Long.toString(child.pid)).start();
            kill.waitFor(1, TimeUnit.SECONDS);
            if (kill.isAlive()) {
                kill.destroyForcibly();
            }
            while (System.nanoTime() < deadline && child.matches(snapshot().get(child.pid))) {
                Thread.sleep(25);
            }
        } catch (IOException e) {
            log.debug("Cannot terminate shell descendant {}: {}", child.pid, e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static boolean isPosix() {
        return new java.io.File("/bin/ps").canExecute() && new java.io.File("/bin/kill").canExecute();
    }

    static long currentPid() {
        String runtime = ManagementFactory.getRuntimeMXBean().getName();
        return Long.parseLong(runtime.substring(0, runtime.indexOf('@')));
    }

    static Long pid(Process process) {
        try {
            try {
                return ((Number) Process.class.getMethod("pid").invoke(process)).longValue();
            } catch (NoSuchMethodException e) {
                Field field = process.getClass().getDeclaredField("pid");
                field.setAccessible(true);
                return ((Number) field.get(process)).longValue();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            log.debug("Cannot identify shell process: {}", e.getMessage());
            return null;
        }
    }

    static long parentPid(long pid) {
        ProcessIdentity entry = snapshot().get(pid);
        return entry == null ? -1 : entry.parent;
    }

    static boolean isAlive(long pid) {
        return snapshot().containsKey(pid);
    }

    static void terminateTestProcess(long pid) {
        ProcessIdentity child = snapshot().get(pid);
        if (child != null) {
            terminateChild(child, System.nanoTime() + TimeUnit.SECONDS.toNanos(1));
        }
    }

    private static Map<Long, ProcessIdentity> snapshot() {
        Map<Long, ProcessIdentity> result = new HashMap<>();
        Process ps = null;
        try {
            ProcessBuilder builder =
                    new ProcessBuilder("/bin/ps", "-ax", "-o", "pid=", "-o", "ppid=",
                            "-o", "stat=", "-o", "lstart=");
            builder.environment().put("LC_ALL", "C");
            ps = builder.redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(ps.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] fields = line.trim().split("\\s+", 4);
                    if (fields.length == 4 && fields[0].matches("[0-9]+")
                            && fields[1].matches("[0-9]+") && !fields[2].startsWith("Z")) {
                        long pid = Long.parseLong(fields[0]);
                        result.put(pid, new ProcessIdentity(pid, Long.parseLong(fields[1]), fields[3]));
                    }
                }
            }
        } catch (IOException e) {
            log.debug("Cannot observe shell descendants: {}", e.getMessage());
        } finally {
            if (ps != null && ps.isAlive()) {
                ps.destroyForcibly();
            }
        }
        return result;
    }

    private static final class ProcessIdentity {
        private final long pid;
        private final long parent;
        private final String startedAt;
        private int depth;

        private ProcessIdentity(long pid, long parent, String startedAt) {
            this.pid = pid;
            this.parent = parent;
            this.startedAt = startedAt;
        }

        private boolean matches(ProcessIdentity candidate) {
            return candidate != null && startedAt.equals(candidate.startedAt);
        }
    }
}
