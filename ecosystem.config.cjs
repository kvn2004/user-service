module.exports = {
  apps: [{
    name: 'user-service',
    script: '/opt/hostel-maintenance/user-service.jar',
    interpreter: 'none',
    exec_mode: 'fork',
    autorestart: true,
    max_restarts: 10,
    restart_delay: 5000,
    out_file: '/var/log/hostel-maintenance/user-service-out.log',
    error_file: '/var/log/hostel-maintenance/user-service-error.log',
    time: true,
    env: {
      SPRING_PROFILES_ACTIVE: 'gcp',
      USER_SERVICE_PORT: '8081'
    }
  }]
};
