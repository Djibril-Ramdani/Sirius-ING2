pipeline {
    agent any

    environment {
        BACK_HOST = 'echoprintback@192.168.0.5'   // back-stagging (réseau cicd)
        RP_HOST   = 'echoprintrp@192.168.0.6'     // RP-stagging (réseau cicd)
        SSH_OPTS  = '-o StrictHostKeyChecking=no'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build back') {
            steps {
                dir('apps/api') {
                    sh 'mvn -B clean package -DskipTests'
                }
            }
        }

        stage('Deploy staging - back') {
            steps {
                sh "scp ${SSH_OPTS} apps/api/target/echoprint-back.jar ${BACK_HOST}:/opt/echoprint/echoprint-back.jar"
                sh "ssh ${SSH_OPTS} ${BACK_HOST} 'sudo systemctl restart echoprint-back'"
            }
        }

        stage('Deploy staging - front') {
            steps {
                sh "scp ${SSH_OPTS} apps/web/index.html ${RP_HOST}:/var/www/echoprint/index.html"
            }
        }

        stage('Smoke test') {
            steps {
                sh 'sleep 15 && curl -sf http://192.168.0.5:8080/api/health'
            }
        }
    }
}
