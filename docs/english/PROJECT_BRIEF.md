# VulnFollowUp — English project brief (draft)

## Purpose

VulnFollowUp is an educational, defensive application for tracking and prioritising software vulnerabilities affecting an organisation's assets and ICT providers. It uses synthetic sample data and public CVE identifiers; it is not a vulnerability scanner.

## Users

- **Administrator:** manages assets and ICT providers and can review vulnerability records.
- **Analyst:** records vulnerabilities, assesses CVSS, and tracks remediation.
- **Viewer:** reads authorised dashboards, records, and provider reports.

## Current architecture

- Ionic and Angular client, reusable as a Capacitor Android application.
- Java 21 / Spring Boot REST API with server-side role checks.
- PostgreSQL on Supabase; JPA repositories for domain operations and JDBC for transactional batch import.
- Supabase Auth issues access tokens; the backend resolves the application role from the profile table.

## Current Hito 60 evidence

- Reproducible SQL schema and seed scripts.
- Import sample with 25 CVE records and a separate invalid batch for rollback tests.
- Role-protected API, optimistic concurrency, background import jobs, and automated backend tests.
- Postman collection, use-case specification, and initial mobile wireframes are being prepared in this repository.

## Draft executive summary

Small financial organisations need a clear view of which technology assets are affected by vulnerabilities, which providers support those assets, and what remediation work is still open. VulnFollowUp provides a central, role-controlled register and a consistent CVSS-based prioritisation workflow. Its first milestone demonstrates traceable data, transactional imports, and a REST API. The next iterations focus on completing the mobile and web workflows, accessibility, reporting, and validation with the teaching team.

## Sections to complete before submission

1. Add the final scope and screenshots after the UI is implemented.
2. Add verified deployment instructions and a production API URL.
3. Review terminology and the final executive summary with the English teacher.
4. Add a bilingual glossary of at least 30 terms and the final UI translations.
5. Replace this draft status summary with measured test/build evidence from the final release.

## Glossary starter

| English | Spanish |
|---|---|
| Asset | Activo |
| Vulnerability | Vulnerabilidad |
| Remediation | Remediación |
| Severity | Severidad |
| Assessment | Valoración |
| Access token | Token de acceso |
| Role-based access control | Control de acceso basado en roles |
| Audit log | Registro de auditoría |
| Transaction | Transacción |
| Rollback | Reversión |
| Optimistic locking | Bloqueo optimista |
| ICT provider | Proveedor TIC |
