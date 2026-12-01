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

package io.agentscope.durable.agentscope;


final class PreparationTiming implements AutoCloseable {
    private static final java.util.logging.Logger LOG =
            java.util.logging.Logger.getLogger(PreparationTiming.class.getName());

    private final String stage;
    private final long started = System.nanoTime();

    private PreparationTiming(String stage) {
        this.stage = stage;
    }

    static PreparationTiming start(String stage, String turnId) {
        return LOG.isLoggable(java.util.logging.Level.FINEST) ? new PreparationTiming(stage) : null;
    }

    @Override
    public void close() {
        LOG.log(
                java.util.logging.Level.FINEST,
                "Durable preparation {0}: {1}ns",
                new Object[] {stage, System.nanoTime() - started});
    }
}
