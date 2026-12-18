# Requirements Run Log

| Run # | Timestamp | Input Source | Output (Artifact / IDs) | Status | Note |
| --- | --- | --- | --- | --- | --- |
| 1 | 2026-12-18 15:13 IST | userstory.md (Confluence PRD 1081345, pasted by user; Confluence unreachable) | requirements.md, FR-001 / AC-001 | Pending review | Retry of Step 1. Skill allows one FR and one AC; AC1-AC3 and TS_LOG_002-007 are not folded into FR-001 and are flagged in Source Coverage. |
| 2 | 2026-12-18 15:17 IST | userstory.md (Confluence PRD 1081345, pasted by user) | requirements.md, FR-001 to FR-006 / AC-001 to AC-006 | Pending review | Revision after user decision: remaining story content split into FR-002 to FR-006 instead of out of scope. FR-001 and AC-001 unchanged. |
| 3 | 2026-12-18 15:27 IST | userstory.md (Confluence PRD 1081345, pasted by user); CLAUDE.md (NFR-002); design-review DR-001, DR-002 | requirements.md, FR-004 (partially verifiable) / NFR-002 / AC-004, AC-007 | Pending review | Resolved DR-001 (added NFR-002 HTTPS-only guard, AC-007; NFR-001 left unassigned) and DR-002 (FR-004 partially verifiable, best-effort check). Other FRs and IDs unchanged. Not committed. |
| 4 | 2026-12-18 15:48 IST | userstory.md (Confluence PRD 1081345, pasted by user); CLAUDE.md (NFR-002); design-review DR-015; user-provided login URL | requirements.md, NFR-002 / AC-007, AC-008 | Pending review | Added AC-008 (post-submit https check, DR-015) and closed the post-submit AC gap. Recorded login page URL as user-provided base.url; removed the Not Found question. Dashboard prefix unchanged. IDs unchanged. Not committed. |
