import { defineRailway, github, postgres, project, service } from "railway/iac";

export const partial = "backend";

export default defineRailway(() => {
  const db = postgres("postgres");

  const backend = service("backend", {
    source: github("solitar-dev/backend", { branch: "prod" }),
    build: { builder: "DOCKERFILE", dockerfilePath: "Dockerfile" },
    env: {
      PORT: "8080",
      DB_HOST: db.env.PGHOST,
      DB_PORT: db.env.PGPORT,
      DB_NAME: db.env.PGDATABASE,
      DB_USERNAME: db.env.PGUSER,
      DB_PASSWORD: db.env.PGPASSWORD,
    },
  });

  return project("solitar", { resources: [db, backend] });
});