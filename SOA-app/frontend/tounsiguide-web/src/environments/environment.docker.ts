// Docker configuration: the browser reaches the API Gateway on http://localhost:8080
export const environment = {
  production: true,
  apiBaseUrl: 'http://localhost:8080',
  keycloak: {
    url: 'http://localhost:8180',
    realm: 'tounsiguide',
    clientId: 'tounsiguide-web',
  },
};
