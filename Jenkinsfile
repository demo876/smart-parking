```groovy
pipeline {
    agent any

    tools {
        jdk 'jdk17'
        maven 'Maven-3.10'
    }

    environment {
        SONARQUBE_SERVER = 'SonarQube-Local'
        DOCKER_IMAGE = 'rakshithaniranjan/smart-parking'
        SMOKE_CONTAINER = 'smart-parking-smoke'
    }

    triggers {
        githubPush()
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Selenium TestNG') {
            steps {
                bat 'mvn -B clean verify'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv("${SONARQUBE_SERVER}") {
                    withCredentials([string(
                        credentialsId: 'sonar-token',
                        variable: 'SONAR_TOKEN'
                    )]) {
                        bat 'mvn -B sonar:sonar -Dsonar.token=%SONAR_TOKEN%'
                    }
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                bat 'docker build -t %DOCKER_IMAGE%:%BUILD_NUMBER% -t %DOCKER_IMAGE%:latest .'
            }
        }

        stage('Docker Smoke Test') {
            steps {
                script {
                    bat 'docker rm -f %SMOKE_CONTAINER% 2>nul || exit /b 0'

                    try {
                        bat 'docker run -d --name %SMOKE_CONTAINER% -p 18080:8080 %DOCKER_IMAGE%:%BUILD_NUMBER%'

                        bat '''
                        powershell -NoProfile -ExecutionPolicy Bypass -Command "$ok=$false; for($i=0; $i -lt 30; $i++){ try { $r=Invoke-WebRequest -Uri 'http://localhost:18080' -UseBasicParsing -TimeoutSec 2; if($r.StatusCode -eq 200){$ok=$true; break} } catch {}; Start-Sleep -Seconds 2 }; if(-not $ok){ Write-Host 'Smoke test failed'; exit 1 } else { Write-Host 'Smoke test passed: application returned HTTP 200' }"
                        '''
                    } finally {
                        bat 'docker rm -f %SMOKE_CONTAINER% 2>nul || exit /b 0'
                    }
                }
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    bat 'echo %DOCKER_PASS%| docker login -u %DOCKER_USER% --password-stdin'
                    bat 'docker push %DOCKER_IMAGE%:%BUILD_NUMBER%'
                    bat 'docker push %DOCKER_IMAGE%:latest'
                    bat 'docker logout'
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/*.jar,target/surefire-reports/*', allowEmptyArchive: true
            bat 'docker rm -f %SMOKE_CONTAINER% 2>nul || exit /b 0'
        }

        success {
            echo 'Smart Parking CI/CD pipeline completed successfully. Docker smoke test passed.'
        }

        failure {
            echo 'Pipeline failed. Review the stage logs and TestNG reports.'
        }
    }
}
```
