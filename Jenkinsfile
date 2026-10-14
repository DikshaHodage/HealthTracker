pipeline {
    agent any

    environment {
        DOCKER_IMAGE = "healthy-habit-tracker"
        DOCKER_TAG = "${env.BUILD_NUMBER}"
        APP_PORT = "8080"
    }

    parameters {
        string(name: 'DEPLOY_PORT', defaultValue: '8080', description: 'Port to deploy the application on')
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building the application with Maven...'
                bat 'mvn clean compile -B'
            }
        }

        stage('Unit Test') {
            steps {
                echo 'Running unit tests...'
                bat 'mvn test -B'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
                failure {
                    echo 'Unit tests FAILED! Stopping pipeline.'
                }
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging the application...'
                bat 'mvn package -DskipTests -B'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Integration Test') {
            steps {
                echo 'Running Selenium integration tests...'
                bat 'mvn verify -B'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/*.xml'
                }
                failure {
                    echo 'Integration tests FAILED! Stopping deployment.'
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image...'
                bat "docker build -t ${DOCKER_IMAGE}:${DOCKER_TAG} -t ${DOCKER_IMAGE}:latest ."
            }
        }

        stage('Docker Push') {
            steps {
                echo 'Pushing Docker image to registry...'
                // For Docker Hub: docker push username/healthy-habit-tracker:tag
                bat "docker tag ${DOCKER_IMAGE}:${DOCKER_TAG} ${DOCKER_IMAGE}:${DOCKER_TAG}"
                echo 'Image tagged and ready for push to registry.'
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying application container...'
                bat """
                    docker stop ${DOCKER_IMAGE} || exit 0
                    docker rm ${DOCKER_IMAGE} || exit 0
                """
                bat """
                    docker run -d --name ${DOCKER_IMAGE} \
                    -p ${params.DEPLOY_PORT}:8080 \
                    -e APP_PORT=8080 \
                    ${DOCKER_IMAGE}:${DOCKER_TAG}
                """
                echo "Application deployed at http://localhost:${params.DEPLOY_PORT}"
            }
        }

        stage('Health Check') {
            steps {
                echo 'Performing health check...'
                sleep(time: 15, unit: 'SECONDS')
                bat "curl -f http://localhost:${params.DEPLOY_PORT}/actuator/health || exit 1"
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check the logs above.'
        }
        always {
            echo 'Cleaning up workspace...'
            cleanWs()
        }
    }
}
