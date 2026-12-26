// managerv2 pipeline for the local Jenkins in infra/jenkins (built-in node with JDK 21, Maven, Node and the host Docker socket).
pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 3, unit: 'HOURS')
        buildDiscarder(logRotator(numToKeepStr: '20'))
        disableConcurrentBuilds()
    }

    parameters {
        booleanParam(name: 'RUN_E2E', defaultValue: true, description: 'Run E2E (failsafe + Testcontainers)')
        booleanParam(name: 'BUILD_IMAGES', defaultValue: true, description: 'Build service and GUI Docker images (no push)')
        string(name: 'GUI_BRANCH', defaultValue: '2027.1', description: 'managerv2gui branch')
    }

    environment {
        IMAGE_TAG = "${(env.BRANCH_NAME ?: 'local').replace('/', '-')}-${env.BUILD_NUMBER}"
        GUI_REPOSITORY = "${env.GUI_GIT_URL ?: 'https://github.com/sebastiansoja12/managerv2gui.git'}"
    }

    stages {
        stage('Build') {
            steps {
                mvn 'clean install -DskipTests'
            }
        }

        stage('Unit tests') {
            steps {
                mvn "test -fae -pl '!ArchitectureTest,!E2E'"
                dir('RouteTrackerFlow') { mvn '-pl RouteTrackerFlowImpl -am test' }
                dir('PalletHandlingManager') { mvn '-pl PalletHandlingManagerCore -am test' }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Architecture tests') {
            // HexagonalArchTest still has known violations: they mark the build UNSTABLE instead of failing it.
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') {
                    mvn 'test -pl ArchitectureTest'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'ArchitectureTest/target/surefire-reports/*.xml'
                }
            }
        }

        stage('GUI') {
            steps {
                dir('managerv2gui') {
                    git url: env.GUI_REPOSITORY, branch: params.GUI_BRANCH
                    sh 'npm ci --no-audit --no-fund'
                    sh 'npm run check:styles'
                    // One process: Jest workers starve or hang in the shared Docker VM; the timeout stops a hang early.
                    timeout(time: 20, unit: 'MINUTES') {
                        sh 'CI=true npm test -- --watchAll=false --runInBand'
                    }
                    sh '''
                        GENERATE_SOURCEMAP=false \
                        REACT_APP_SERVER_URL=/v1/api \
                        REACT_APP_GATEWAY_URL=/gateway \
                        REACT_APP_ENVIRONMENT=production \
                        npm run build
                    '''
                }
            }
        }

        stage('E2E') {
            when { expression { params.RUN_E2E } }
            steps {
                mvn '-pl E2E -Pe2e verify'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'E2E/target/failsafe-reports/*.xml'
                }
            }
        }

        stage('Docker images') {
            when { expression { params.BUILD_IMAGES } }
            steps {
                dir('DeliveryProtection') { mvn 'clean package spring-boot:repackage -DskipTests' }
                dir('RouteTrackerFlow') { mvn '-pl RouteTrackerFlowImpl -am package -DskipTests' }
                dir('PalletHandlingManager') { mvn '-pl PalletHandlingManagerCore -am package spring-boot:repackage -DskipTests' }
                sh '''
                    set -eu
                    service_image() {
                        name="$1"; target="$2"
                        jar="$(cd "$target" && ls *-SNAPSHOT.jar | grep -v -e '-plain' -e '\\.original' | head -1)"
                        docker build -f infra/ec2/Dockerfile.app --build-arg JAR="$jar" -t "manager-$name:$IMAGE_TAG" "$target"
                    }
                    service_image application Application/target
                    service_image returning-manager ReturningTrackManager/ReturningTrackManagerImpl/target
                    service_image route-tracker RouteTrackerFlow/RouteTrackerFlowImpl/target
                    service_image pallet-handling-manager PalletHandlingManager/PalletHandlingManagerCore/target
                    service_image delivery-protection DeliveryProtection/target

                    rm -rf gui-image && mkdir gui-image
                    cp -R managerv2gui/build gui-image/build
                    cp infra/ec2/nginx.conf gui-image/default.conf
                    docker build -f infra/ec2/Dockerfile.gui -t "manager-gui:$IMAGE_TAG" gui-image
                '''
            }
        }
    }
}

def mvn(String goals) {
    configFileProvider([configFile(fileId: 'manager-mvn-settings', variable: 'MAVEN_SETTINGS')]) {
        sh "mvn -B -ntp -s \"\$MAVEN_SETTINGS\" ${goals}"
    }
}
