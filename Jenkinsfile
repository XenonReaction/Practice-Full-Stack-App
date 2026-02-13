pipeline {
    agent any

    environment {
        // Docker Hub credentials (configure in Jenkins: Manage Jenkins > Credentials)
        DOCKER_HUB_CREDENTIALS = credentials('docker-hub-credentials')
        DOCKER_HUB_USERNAME = 'your-dockerhub-username'

        // Image names
        EUREKA_IMAGE = "${DOCKER_HUB_USERNAME}/practice-eureka-server"
        GATEWAY_IMAGE = "${DOCKER_HUB_USERNAME}/practice-api-gateway"
        USER_SERVICE_IMAGE = "${DOCKER_HUB_USERNAME}/practice-user-service"
        BIO_SERVICE_IMAGE = "${DOCKER_HUB_USERNAME}/practice-bio-service"
        ANGULAR_IMAGE = "${DOCKER_HUB_USERNAME}/practice-angular-app"

        // Version tag (use build number or git commit)
        VERSION = "${env.BUILD_NUMBER}"
        GIT_COMMIT_SHORT = sh(returnStdout: true, script: 'git rev-parse --short HEAD').trim()
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm
                sh 'git rev-parse --short HEAD > .git/commit-id'
            }
        }

        stage('Backend Tests') {
            parallel {
                stage('Test User Service') {
                    steps {
                        dir('backend/user-service') {
                            echo 'Running User Service tests...'
                            sh 'mvn clean test'
                        }
                    }
                    post {
                        always {
                            junit 'backend/user-service/target/surefire-reports/*.xml'
                        }
                    }
                }

                stage('Test Bio Service') {
                    steps {
                        dir('backend/bio-service') {
                            echo 'Running Bio Service tests...'
                            sh 'mvn clean test'
                        }
                    }
                    post {
                        always {
                            junit 'backend/bio-service/target/surefire-reports/*.xml'
                        }
                    }
                }
            }
        }

        stage('Frontend Tests') {
            steps {
                dir('frontend/angular-app') {
                    echo 'Installing Angular dependencies...'
                    sh 'npm ci'

                    echo 'Running Angular tests...'
                    sh 'npm run test:ci || true'
                }
            }
        }

        stage('Build Docker Images') {
            parallel {
                stage('Build Eureka Server') {
                    steps {
                        dir('backend/eureka-server') {
                            echo 'Building Eureka Server image...'
                            sh "docker build -t ${EUREKA_IMAGE}:${VERSION} -t ${EUREKA_IMAGE}:latest ."
                        }
                    }
                }

                stage('Build API Gateway') {
                    steps {
                        dir('backend/api-gateway') {
                            echo 'Building API Gateway image...'
                            sh "docker build -t ${GATEWAY_IMAGE}:${VERSION} -t ${GATEWAY_IMAGE}:latest ."
                        }
                    }
                }

                stage('Build User Service') {
                    steps {
                        dir('backend/user-service') {
                            echo 'Building User Service image...'
                            sh "docker build -t ${USER_SERVICE_IMAGE}:${VERSION} -t ${USER_SERVICE_IMAGE}:latest ."
                        }
                    }
                }

                stage('Build Bio Service') {
                    steps {
                        dir('backend/bio-service') {
                            echo 'Building Bio Service image...'
                            sh "docker build -t ${BIO_SERVICE_IMAGE}:${VERSION} -t ${BIO_SERVICE_IMAGE}:latest ."
                        }
                    }
                }

                stage('Build Angular App') {
                    steps {
                        dir('frontend/angular-app') {
                            echo 'Building Angular App image...'
                            sh "docker build -t ${ANGULAR_IMAGE}:${VERSION} -t ${ANGULAR_IMAGE}:latest ."
                        }
                    }
                }
            }
        }

        stage('Push to Docker Hub') {
            when {
                branch 'main'
            }
            steps {
                echo 'Logging into Docker Hub...'
                sh 'echo $DOCKER_HUB_CREDENTIALS_PSW | docker login -u $DOCKER_HUB_CREDENTIALS_USR --password-stdin'

                echo 'Pushing images to Docker Hub...'
                sh """
                    docker push ${EUREKA_IMAGE}:${VERSION}
                    docker push ${EUREKA_IMAGE}:latest

                    docker push ${GATEWAY_IMAGE}:${VERSION}
                    docker push ${GATEWAY_IMAGE}:latest

                    docker push ${USER_SERVICE_IMAGE}:${VERSION}
                    docker push ${USER_SERVICE_IMAGE}:latest

                    docker push ${BIO_SERVICE_IMAGE}:${VERSION}
                    docker push ${BIO_SERVICE_IMAGE}:latest

                    docker push ${ANGULAR_IMAGE}:${VERSION}
                    docker push ${ANGULAR_IMAGE}:latest
                """
            }
            post {
                always {
                    sh 'docker logout'
                }
            }
        }

        stage('Deploy to Development') {
            when {
                branch 'develop'
            }
            steps {
                echo 'Deploying to development environment...'
                dir('database') {
                    sh 'docker compose down'
                    sh 'docker compose up -d'
                }
            }
        }
    }

    post {
        always {
            echo 'Cleaning up Docker images...'
            sh 'docker image prune -f'
        }

        success {
            echo 'Pipeline completed successfully!'
            emailext (
                subject: "Jenkins Build #${BUILD_NUMBER} - SUCCESS",
                body: """
                    Build: ${BUILD_NUMBER}
                    Status: SUCCESS
                    Git Commit: ${GIT_COMMIT_SHORT}

                    Check console output at ${BUILD_URL}
                """,
                to: '${DEFAULT_RECIPIENTS}'
            )
        }

        failure {
            echo 'Pipeline failed!'
            emailext (
                subject: "Jenkins Build #${BUILD_NUMBER} - FAILED",
                body: """
                    Build: ${BUILD_NUMBER}
                    Status: FAILED
                    Git Commit: ${GIT_COMMIT_SHORT}

                    Check console output at ${BUILD_URL}
                """,
                to: '${DEFAULT_RECIPIENTS}'
            )
        }
    }
}
