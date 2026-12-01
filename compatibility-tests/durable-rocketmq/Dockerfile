FROM apache/rocketmq:5.5.0@sha256:7e8f6c9dbd9df742ed26ba69c00d4ad69e2f86a56f3ca7782ff8144dd0798132

USER root
ENV ROCKETMQ_VERSION=5.5.1 ROCKETMQ_HOME=/home/rocketmq/rocketmq-5.5.1
RUN set -eu; \
    archive=/tmp/rocketmq-all-5.5.1-bin-release.zip; \
    curl -fsSL --retry 3 --connect-timeout 15 --max-time 300 \
        https://dist.apache.org/repos/dist/release/rocketmq/5.5.1/rocketmq-all-5.5.1-bin-release.zip \
        -o "$archive"; \
    printf '%s  %s\n' '21555d9bd79792ac89f246566f19f58e300784c59b96289fd0c74db14787861081fb60ebb95cf541bf20a3e508bf3b70feb9596ea3ba6dc5dc88fa6081f00577' "$archive" | sha512sum -c -; \
    cd /tmp; \
    jar xf "$archive"; \
    mv rocketmq-all-5.5.1-bin-release "$ROCKETMQ_HOME"; \
    install -m 0755 /home/rocketmq/rocketmq-5.5.0/bin/docker-entrypoint.sh "$ROCKETMQ_HOME/bin/docker-entrypoint.sh"; \
    chown -R rocketmq:rocketmq "$ROCKETMQ_HOME"; \
    rm "$archive"

WORKDIR /home/rocketmq/rocketmq-5.5.1/bin
USER rocketmq
