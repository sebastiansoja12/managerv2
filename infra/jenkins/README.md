# Local Jenkins

Jenkins in Docker with configuration as code. It builds `managerv2` from GitHub through the multibranch job `managerv2`, which `jenkins.yaml` creates on startup.

```bash
cd infra/jenkins
cp .env.example .env   # set JENKINS_ADMIN_PASSWORD
docker compose up -d --build
```

UI: http://localhost:8095 (user and password from `.env`).

- `Dockerfile`: `jenkins/jenkins:lts-jdk21` plus Maven, Node, Docker CLI and the plugins from `plugins.txt`. Builds run on the built-in node.
- `jenkins.yaml` (JCasC, mounted read-only): admin user, Maven settings file `manager-mvn-settings` and the multibranch job (branches from `MANAGER_BRANCHES`, scan every 5 min). After editing it, run `docker compose restart`. Changes made in the UI are lost on restart.
- Docker: the host socket is mounted. Testcontainers (EventOutbox, Common, E2E) and image builds use the host daemon, with no privileged DinD and a shared image cache. `entrypoint.sh` gives the `jenkins` user access to the socket. Socket access is root on the Docker host, so keep Jenkins on `127.0.0.1` only.
- Pipeline (`/Jenkinsfile`): Build → Unit tests → Architecture tests (failures only mark the build UNSTABLE) → GUI (`managerv2gui`: style check, tests, build) → E2E (`RUN_E2E`) → Docker images `manager-*:<branch>-<build>` (`BUILD_IMAGES`, not pushed).
- Jenkins builds only what is pushed to GitHub. Data, including the Maven cache, lives in the `manager-jenkins_jenkins_home` volume.
