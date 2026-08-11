import fs from 'fs';
import path from 'path';
import { execSync } from 'child_process';

const dist = path.resolve('dist');
const builderDir = path.resolve('../docs/builder');

console.log('Building web app...');
execSync('npm run build', { stdio: 'inherit' });

console.log('Copying builder app to docs folder...');
if (fs.existsSync(builderDir)) {
  fs.rmSync(builderDir, { recursive: true, force: true });
}
fs.mkdirSync(builderDir, { recursive: true });
fs.cpSync(dist, builderDir, { recursive: true });

console.log('Done! The web app has been updated in the /docs/builder folder.');
console.log('To publish, simply commit and push your changes to the main branch:');
console.log('git add ../docs/builder');
console.log('git commit -m "Update web app build"');
console.log('git push origin main');
