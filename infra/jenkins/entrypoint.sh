#!/bin/sh
# Gives the jenkins user access to the host Docker socket, then starts Jenkins as jenkins (not root).
# Docker Desktop mounts the socket as root:root 0755, Linux as root:docker 0660: join the owning group and make it writable for it.
set -eu

sock=/var/run/docker.sock
if [ -S "$sock" ]; then
    gid="$(stat -c %g "$sock")"
    group="$(getent group "$gid" | cut -d: -f1 || true)"
    if [ -z "$group" ]; then
        group=docker-host
        groupadd -g "$gid" "$group"
    fi
    usermod -aG "$group" jenkins
    chmod g+rw "$sock"
fi

export HOME=/var/jenkins_home
exec setpriv --reuid=jenkins --regid=jenkins --init-groups /usr/bin/tini -- /usr/local/bin/jenkins.sh "$@"
