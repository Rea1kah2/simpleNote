// Vercel Serverless Function: /api/data
// Retired in Almi 2.0 — Unauthenticated global sync endpoint locked down for user privacy.

module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
  res.setHeader("Content-Type", "application/json; charset=utf-8");
  res.setHeader("Cache-Control", "no-store, max-age=0");

  if (req.method === "OPTIONS") {
    return res.status(200).end();
  }

  if (req.query && req.query.ping === "true") {
    return res.status(200).json({
      status: "deprecated",
      appName: "Almi Backend",
      version: "2.0.0",
      message: "Endpoint sinkronisasi publik lama telah dinonaktifkan. Almi 2.0 menggunakan autentikasi per akun via Supabase RLS."
    });
  }

  return res.status(410).json({
    error: "ENDPOINT_RETIRED",
    message: "Endpoint /api/data tanpa autentikasi telah dinonaktifkan demi keamanan privasi pengguna. Silakan perbarui aplikasi Almi dan masuk dengan akun Anda."
  });
};
