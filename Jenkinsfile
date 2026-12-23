pipeline {
    agent { label 'windows-docker' }

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {
        DOCKER_IMAGE = 'ayyubhi/dockerhub-java-app:jenkins'
    }

    stages {
        stage('Checkout GitHub source code') {
            steps {
                checkout scm
            }
        }

        stage('Maven compilation') {
            steps {
                bat 'mvn -B -ntp -Dmaven.compiler.release=17 clean compile'
            }
        }

        stage('JUnit testing') {
            steps {
                script {
                    env.TEST_EXIT = bat(returnStatus: true, script: 'mvn -B -ntp -Dmaven.compiler.release=17 -DfailIfNoTests=true test').toString()
                }
            }
        }

        stage('Publish JUnit test results') {
            steps {
                script {
                    def tests = junit(testResults: 'target/surefire-reports/TEST-*.xml')
                    if (env.TEST_EXIT != '0' || currentBuild.currentResult != 'SUCCESS' ||
                            tests.totalCount < 5 || tests.failCount != 0 || tests.skipCount != 0) {
                        error('JUnit verification failed. Docker publication stopped.')
                    }
                }
            }
        }

        stage('Docker image build') {
            steps {
                bat 'docker build -t %DOCKER_IMAGE% .'
            }
        }

        stage('Docker Hub authentication') {
            steps {
                script {
                    env.REGISTRY_CONFIG = "${pwd(tmp: true)}/registry-${env.BUILD_NUMBER}"
                    env.ENGINE_HOST = bat(returnStdout: true, script: '@docker context inspect --format "{{.Endpoints.docker.Host}}"').trim()
                    if (env.ENGINE_HOST != 'npipe:////./pipe/dockerDesktopLinuxEngine') {
                        error('Expected the local Docker Desktop Linux engine.')
                    }
                }
                dir(env.REGISTRY_CONFIG) {
                    // Keep Docker CLI authentication separate from the desktop user's login.
                    writeFile file: 'config.json', text: '{"auths":{"https://index.docker.io/v1/":{}}}'
                }
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER', passwordVariable: 'DOCKERHUB_TOKEN')]) {
                    powershell '''
                        # Keep Windows PowerShell from prefixing Docker's stdin with a UTF-8 BOM.
                        $OutputEncoding = [Console]::InputEncoding = [System.Text.UTF8Encoding]::new($false)
                        $env:DOCKERHUB_TOKEN | docker --config $env:REGISTRY_CONFIG --host $env:ENGINE_HOST login --username $env:DOCKERHUB_USER --password-stdin
                        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
                    '''
                }
            }
        }

        stage('Push Docker image to Docker Hub') {
            steps {
                bat 'docker --config "%REGISTRY_CONFIG%" --host "%ENGINE_HOST%" push %DOCKER_IMAGE%'
            }
        }
    }

    post {
        always {
            script {
                if (env.REGISTRY_CONFIG) {
                    dir(env.REGISTRY_CONFIG) { deleteDir() }
                }
            }
        }
        cleanup {
            cleanWs(deleteDirs: true, disableDeferredWipeout: true)
        }
    }
}
