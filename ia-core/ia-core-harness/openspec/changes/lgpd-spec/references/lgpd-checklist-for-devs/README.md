# 🛡️ LGPD & Security Checklist for Developers

A practical checklist designed to help developers ensure their applications comply with **LGPD (General Data Protection Law)** and basic data security principles. 

This guide focuses on "Privacy by Design" implementation during the software development lifecycle (SDLC).

---

## 🔒 1. Data Collection & Minimization
*Is the data really necessary?*

- [ ] **Necessity:** Am I collecting ONLY the data strictly necessary for the feature to work?
- [ ] **Consent:** Is there a clear "checkbox" or consent mechanism for the user to agree to data processing?
- [ ] **Transparency:** Does the UI clearly state *why* this data is being requested?

## 🔐 2. Storage & Encryption (Cryptography)
*How do we protect data at rest?*

- [ ] **Passwords:** Are passwords hashed using strong algorithms (e.g., Bcrypt, Argon2)? **Never** store plain text passwords.
- [ ] **Sensitive Data:** Are CPFs, RGs, and Health Data encrypted in the database columns?
- [ ] **Backups:** Are database backups also encrypted and stored securely?

## 📡 3. Transmission Security
*How do we protect data in transit?*

- [ ] **HTTPS/TLS:** Is SSL/TLS enforced on all API endpoints?
- [ ] **No Sensitive Data in URL:** Ensure IDs, Tokens, or PII (Personal Identifiable Information) are passed via Body/Headers, never in the URL query string.

## 👤 4. User Rights (The "Right to be Forgotten")
*Can the user control their data?*

- [ ] **Export:** Can the user download a copy of all their data (JSON/PDF)?
- [ ] **Anonymization:** If a user deletes their account, is their data deleted OR anonymized effectively?
- [ ] **Edit:** Can the user easily update their personal information?

## 🛡️ 5. Access Control
*Who can see what?*

- [ ] **Least Privilege:** Does the database user have only the permissions needed? (e.g., The API user shouldn't be able to `DROP TABLE`).
- [ ] **Logs:** Are access logs kept without exposing sensitive data (e.g., masking credit card numbers in logs)?

---

## ⚠️ Disclaimer
This checklist is a technical guideline for developers and does not constitute legal advice. Always consult with a Data Protection Officer (DPO) or legal team.
