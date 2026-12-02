// Starts the Docker Compose Keycloak container if it is not already running on port 8180.
import { spawn } from 'node:child_process';
import { ROOT } from './config.mjs';

const child = spawn('docker', ['compose', 'up', 'keycloak'], { cwd: ROOT, stdio: 'inherit' });
const stop = () => child.kill();
process.on('SIGINT', stop);
process.on('SIGTERM', stop);
process.on('exit', stop);
child.on('exit', code => process.exit(code ?? 0));
