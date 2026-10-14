pipeline {
    agent any

    environment {
        DOCKER_IMAGE = "healthy-habit-tracker"
        DOCKER_TAG = "${env.BUILD_NUMBER}"
        APP_PORT = "8080"
        PATH = "C:\\Program Files\\Java\\apache-maven-3.9.16\\bin;C:\\Users\\Darshan\\AppData\\Local\\Programs\\DockerDesktop\\resources\\bin;${env.PATH}"
        MAVEN_OPTS = "-XX:+EnableDynamicAgentLoading"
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
                bat 'mvn test -B -Dspring.profiles.active=test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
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
                echo 'Skipping Selenium tests in CI environment...'
                echo 'Integration tests require a display and browser.'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image...'
                bat "docker build -t %DOCKER_IMAGE%:%DOCKER_TAG% -t %DOCKER_IMAGE%:latest ."
            }
        }

        stage('Docker Push') {
            steps {
                echo 'Pushing Docker image to registry...'
                bat "docker tag %DOCKER_IMAGE%:%DOCKER_TAG% %DOCKER_IMAGE%:%DOCKER_TAG%"
                echo 'Image tagged and ready for push to registry.'
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying application container...'
                bat "docker stop %DOCKER_IMAGE% 2>nul || exit /b 0"
                bat "docker rm %DOCKER_IMAGE% 2>nul || exit /b 0"
                bat "docker run -d --name %DOCKER_IMAGE% -p %DEPLOY_PORT%:8080 -e APP_PORT=8080 %DOCKER_IMAGE%:%DOCKER_TAG%"
                echo "Application deployed at http://localhost:${params.DEPLOY_PORT}"
            }
        }

        stage('Health Check') {
            steps {
                echo 'Performing health check...'
                sleep(time: 30, unit: 'SECONDS')
                bat "curl -sf http://localhost:%DEPLOY_PORT%/actuator/health || exit 1"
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
            deleteDir()
        }
    }
}
