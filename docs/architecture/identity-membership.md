# Identity and business membership

`User` represents a global account. A `BusinessMembership` associates that account with
one business and owns its business-specific role and status. A user can have multiple
memberships, but a database constraint permits only one membership per user and business.
Memberships reference users and businesses without cascading deletes; deleting either
referenced record is blocked while memberships exist.

Emails are globally unique, stored as lowercase printable ASCII with surrounding ASCII spaces
removed. Other whitespace, control characters, non-ASCII characters, empty values and values
over 150 characters are rejected. This is a normalization policy, not full email address
validation; internationalized addresses require a future explicit design. Callers should use
`findByNormalizedEmail` for unnormalized input; `findByEmail` expects an already normalized
value. The database
rejects unnormalized writes and enforces uniqueness independently of JPA.

Password hashes are currently required for every user. External identity accounts and a
nullable password policy are not implemented. Password hashes are ignored by Jackson; API
boundaries must still use DTOs and must never expose JPA entities.

V2 leaves V1 unchanged, checks for invalid or duplicate normalized legacy emails and fails
before modifying data when found. The migration takes an exclusive users-table lock for
the transaction, so schedule it for a maintenance window. An operator must resolve such conflicts explicitly and
rerun the migration; accounts are never automatically merged. Each existing user's business,
role, status and timestamps become a membership, while user and business IDs and records
remain intact. User status remains on the account and initializes the membership status.
Once migration succeeds, the old user-level business and role columns are removed. Back up
production data before deploying and test the upgrade against a representative copy.

This task does not implement authentication or authorization. Future services must derive
business context from authenticated active membership and must not trust a client-supplied
business ID as authorization.

## Registration

`POST /api/v1/auth/register` creates a business, global owner account, and active OWNER
membership in one transaction. Supply `businessName`, `ownerName`, `email`, and `password`;
success returns HTTP 201 and the three record IDs. A duplicate normalized email returns 409
and invalid inputs return 400 without echoing submitted values. Email input must be printable
ASCII without whitespace and at most 150 characters. Names are required and at most 150
characters. Passwords must contain at least eight characters and no more than 72 UTF-8 bytes
(the BCrypt limit); only BCrypt hashes are stored. No login, tokens, session, or security
filter chain is introduced. Registration currently permits account enumeration through 409
and has no application-level rate limiting; deployment requires appropriate abuse protection.
