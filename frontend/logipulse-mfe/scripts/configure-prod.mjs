import { writeFileSync } from 'node:fs';
import { resolve } from 'node:path';

const apiGatewayUrl = process.env.API_GATEWAY_URL?.replace(/\/$/, '');
const mfeRemessasUrl = process.env.MFE_REMESSAS_URL?.replace(/\/$/, '');
const mfeDashboardSlaUrl = process.env.MFE_DASHBOARD_SLA_URL?.replace(/\/$/, '');

if (apiGatewayUrl) {
  const envContent = `export const environment = {\n  production: true,\n  apiUrl: '${apiGatewayUrl}/api/v1',\n};\n`;
  for (const project of ['mfe-remessas', 'mfe-dashboard-sla']) {
    const target = resolve('projects', project, 'src', 'environments', 'environment.prod.ts');
    writeFileSync(target, envContent, 'utf8');
    console.log(`[configure-prod] Updated ${target} -> ${apiGatewayUrl}/api/v1`);
  }

  const shellEnvContent = `export const environment = {\n  production: true,\n  apiGatewayUrl: '${apiGatewayUrl}',\n};\n`;
  const shellTarget = resolve('projects', 'mfe-shell', 'src', 'environments', 'environment.prod.ts');
  writeFileSync(shellTarget, shellEnvContent, 'utf8');
  console.log(`[configure-prod] Updated ${shellTarget} -> ${apiGatewayUrl}`);
}

if (mfeRemessasUrl && mfeDashboardSlaUrl) {
  const manifest = {
    'mfe-remessas': `${mfeRemessasUrl}/remoteEntry.json`,
    'mfe-dashboard-sla': `${mfeDashboardSlaUrl}/remoteEntry.json`,
  };
  const target = resolve('projects', 'mfe-shell', 'public', 'federation.manifest.json');
  writeFileSync(target, `${JSON.stringify(manifest, null, 2)}\n`, 'utf8');
  console.log(`[configure-prod] Updated ${target}`);
}
