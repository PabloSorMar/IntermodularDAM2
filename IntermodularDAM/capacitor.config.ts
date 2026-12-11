import type { CapacitorConfig } from '@capacitor/cli';

const allowLocalHttp = process.env.CAPACITOR_DEV_HTTP === 'true';

const config: CapacitorConfig = {
  appId: 'com.vulnfollowup.app',
  appName: 'VulnFollowUp',
  webDir: 'www',
  server: {
    androidScheme: allowLocalHttp ? 'http' : 'https',
    cleartext: allowLocalHttp,
  },
};

export default config;
