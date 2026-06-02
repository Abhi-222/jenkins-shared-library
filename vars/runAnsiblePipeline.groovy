def call() {
    pipeline {
        agent any
        
        environment {
            // Placeholder variables to store configuration details
            SLACK_CHANNEL = ''
            ENV_NAME      = ''
            CODE_PATH     = ''
            MESSAGE       = ''
            NEED_APPROVAL = ''
        }

        stages {
            stage('Clone & Load Config') {
                steps {
                    // 1. Clone the project repository code
                    checkout scm
                    
                    // 2. Read the properties file from the cloned code
                    script {
                        def props = readProperties file: 'config.properties'
                        SLACK_CHANNEL = props['SLACK_CHANNEL_NAME']
                        ENV_NAME      = props['ENVIRONMENT']
                        CODE_PATH     = props['CODE_BASE_PATH']
                        MESSAGE       = props['ACTION_MESSAGE']
                        NEED_APPROVAL = props['KEEP_APPROVAL_STAGE']
                    }
                }
            }

            stage('User Approval') {
                when { expression { return NEED_APPROVAL == 'true' } }
                steps {
                    input message: "Approve deployment to ${ENV_NAME}?", ok: "Proceed"
                }
            }

            stage('Playbook Execution') {
                steps {
                    dir("${CODE_PATH}") {
                        // Triggers the playbook inside the specified environment directory
                        ansiblePlaybook playbook: 'site.yml'
                    }
                }
            }
        }
        
        post {
            always {
                echo "Sending notification to ${SLACK_CHANNEL}: ${MESSAGE}"
                // Real slack notification step goes here once plugin is active
            }
        }
    }
}
