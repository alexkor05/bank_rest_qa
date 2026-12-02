
pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    environment {
        COMPOSE_PROJECT_NAME = 'bank_rest_qa'
        DOCKER_NETWORK = 'bank_rest_qa_default'

        APP_REPO = 'https://github.com/alexkor05/bank_rest-main.git'
        APP_BRANCH = 'master'

        APP_URL = 'http://localhost:8081'
    }

    stages {

        stage('Checkout QA project') {
            steps {
                checkout scm
            }
        }

        stage('Checkout application') {
            steps {
                dir('app') {
                    git branch: "${APP_BRANCH}",
                        url: "${APP_REPO}"
                }
            }
        }

        stage('Start infrastructure') {
            steps {
                sh '''
                    set -e

                    docker compose \
                        -p bank_rest_qa \
                        -f docker-compose.qa.yml \
                        up -d --wait --wait-timeout 300

                    docker network connect \
                        bank_rest_qa_default jenkins \
                        2>/dev/null || true
                '''
            }
        }

        stage('Build application') {
            steps {
                dir('app') {
                    sh 'mvn -B clean package -DskipTests'
                }
            }
        }

        stage('Start application') {
            steps {
                dir('app') {
                    withCredentials([
                        string(
                            credentialsId: 'jwt-secret',
                            variable: 'JWT_SECRET'
                        ),
                        string(
                            credentialsId: 'security-card-pass',
                            variable: 'SECURITY_CARD_PASS'
                        ),
                        string(
                            credentialsId: 'security-card-salt',
                            variable: 'SECURITY_CARD_SALT'
                        )
                    ]) {
                        sh '''
                            set -e

                            export DB_USERNAME=postgres
                            export DB_PASSWORD=korobov

                            export SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/bank_cards_qa
                            export SPRING_DATASOURCE_USERNAME=postgres
                            export SPRING_DATASOURCE_PASSWORD=korobov

                            export SPRING_PROFILES_ACTIVE=automation

                            export SPRING_DATA_REDIS_HOST=redis
                            export SPRING_DATA_REDIS_PORT=6379

                            export APP_KAFKA_BOOTSTRAP_SERVERS=kafka:9092

                            APP_JAR=$(find bank_cards_module/target \
                                -maxdepth 1 \
                                -type f \
                                -name 'bank_cards_module-*.jar' \
                                ! -name '*-plain.jar' \
                                | head -n 1)

                            if [ -z "$APP_JAR" ]; then
                                echo "Application JAR not found!"
                                exit 1
                            fi

                            echo "Starting application: $APP_JAR"

                            export JENKINS_NODE_COOKIE=dontKillMe

                            nohup java -jar "$APP_JAR" \
                                > app.log 2>&1 &

                            echo $! > app.pid
                        '''
                    }
                }
            }
        }

//         stage('Start application') {
//             steps {
//                 dir('app') {
//                     withCredentials([
//                         string(credentialsId: 'jwt-secret', variable: 'JWT_SECRET'),
//                         string(credentialsId: 'security-card-pass', variable: 'SECURITY_CARD_PASS'),
//                         string(credentialsId: 'security-card-salt', variable: 'SECURITY_CARD_SALT')
//                     ]) {
//                         sh '''
//                             set -e
//
//                             # Останавливаем старый экземпляр приложения
//                             if [ -f app.pid ]; then
//                                 OLD_PID=$(cat app.pid)
//
//                                 if kill -0 "$OLD_PID" 2>/dev/null; then
//                                     echo "Stopping old application process: $OLD_PID"
//                                     kill "$OLD_PID" || true
//
//                                     for i in $(seq 1 15); do
//                                         if ! kill -0 "$OLD_PID" 2>/dev/null; then
//                                             break
//                                         fi
//                                         sleep 1
//                                     done
//
//                                     if kill -0 "$OLD_PID" 2>/dev/null; then
//                                         kill -9 "$OLD_PID" || true
//                                     fi
//                                 fi
//
//                                 rm -f app.pid
//                             fi
//
//                             export DB_USERNAME=qa
//                             export DB_PASSWORD=qa
//                             export SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/bank_cards_qa
//                             export SPRING_DATASOURCE_USERNAME=postgres
//                             export SPRING_DATASOURCE_PASSWORD=korobov
//                             export SPRING_DATA_REDIS_HOST=redis
//                             export SPRING_DATA_REDIS_PORT=6379
//                             export APP_KAFKA_BOOTSTRAP_SERVERS=kafka:9092
//
//                             APP_JAR=$(find bank_cards_module/target -maxdepth 1 -type f -name 'bank_cards_module-*.jar' ! -name '*-plain.jar' | head -n 1)
//
//                             if [ -z "$APP_JAR" ]; then
//                                 echo "Application JAR not found!"
//                                 exit 1
//                             fi
//
//                             echo "Starting application: $APP_JAR"
//
//                             export JENKINS_NODE_COOKIE=dontKillMe
//
//                             nohup java -jar "$APP_JAR" --spring.profiles.active=automation --server.port=8081 > app.log 2>&1 &
//
//                             echo $! > app.pid
//                         '''
//                     }
//                 }
//             }
//         }

        stage('Wait for application') {
            steps {
                sh '''
                    for i in $(seq 1 90); do

                        HTTP_CODE=$(curl -s \
                            -o /dev/null \
                            -w "%{http_code}" \
                            -X POST "$APP_URL/api/auth/login" \
                            -H "Content-Type: application/json" \
                            -d '{}' || true)

                        if [ "$HTTP_CODE" != "000" ]; then
                            echo "Application is ready. HTTP: $HTTP_CODE"
                            exit 0
                        fi

                        sleep 2
                    done

                    echo "Application did not start in time!"
                    exit 1
                '''
            }
        }

        stage('Run API autotests') {
            steps {
                sh 'mvn -B clean test'
            }
        }
    }

    post {

        always {

            junit(
                testResults: 'target/surefire-reports/*.xml',
                allowEmptyResults: true
            )

            script {
                if (fileExists('target/allure-results')) {
                    allure(
                        results: [[path: 'target/allure-results']],
                        allureVersion: 'Allure-2.29.0',
                        reportBuildPolicy: 'ALWAYS'
                    )
                } else {
                    echo 'Allure results directory not found'
                }
            }

            archiveArtifacts(
                artifacts: 'app/app.log',
                allowEmptyArchive: true
            )
//             sh '''
//                 if [ -f app/app.pid ]; then
//                     APP_PID=$(cat app/app.pid)
//
//                     if kill -0 "$APP_PID" 2>/dev/null; then
//                         echo "Stopping application: $APP_PID"
//                         kill "$APP_PID" || true
//
//                         for i in $(seq 1 15); do
//                             if ! kill -0 "$APP_PID" 2>/dev/null; then
//                                 break
//                             fi
//                             sleep 1
//                         done
//
//                         if kill -0 "$APP_PID" 2>/dev/null; then
//                             kill -9 "$APP_PID" || true
//                         fi
//                     fi
//
//                     rm -f app/app.pid
//                 fi
//             '''


            sh '''
                if [ -f app/app.pid ]; then
                    kill "$(cat app/app.pid)" 2>/dev/null || true
                fi
            '''
        }

        success {
            echo 'CI pipeline completed successfully!'
        }

        failure {
            echo 'CI pipeline failed!'
        }

        unstable {
            echo 'CI pipeline completed with unstable tests!'
        }
    }
}
