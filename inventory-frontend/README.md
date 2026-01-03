# Inventory Frontend (Angular)


Credentials

- The backend seeds a default admin user on first run: **admin / Admin@123** (change in production). Use this on the frontend `/login` to sign in.

1. Install dependencies:

   npm install

2. Run the dev server (proxies /api to http://localhost:8080):

   npm start

Notes

- This is a minimal scaffold focused on the invoices module: list, detail, PDF download, CSV export.
- For production, build with `npm run build` and serve the `dist` folder via a static server or integrate with backend static resources.

Components

- `InvoiceListComponent` — displays invoices and Export CSV button
- `InvoiceDetailComponent` — shows invoice items and allows PDF download
- `InvoiceService` — communicates with backend API

Proxy

- The `proxy.conf.json` forwards `/api` requests to the backend running at `http://localhost:8080` for local development.
