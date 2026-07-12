# ShopTrack — Grading Rubric (100 Marks)

| # | Task | Marks |
|---|------|-------|
| 1 | All 3 VMs provisioned, pingable by hostname | 5 |
| 2 | Apache reverse proxy working with TLS | 10 |
| 3 | HTTP → HTTPS redirect (301) | 5 |
| 4 | Postfix relay delivering alert email | 10 |
| 5 | Products REST API (GET, POST, PUT, DELETE) | 15 |
| 6 | Stock IN / OUT endpoints correct | 5 |
| 7 | Invoice created with correct GST calculation | 10 |
| 8 | PDF invoice downloadable via Apache | 10 |
| 9 | Port 3306 locked to VM2 IP only | 10 |
| 10 | SELinux enforcing on all 3 VMs | 10 |
| 11 | systemd service survives reboot | 5 |
| 12 | Backup script creates .sql.gz file | 5 |
| **Total** | | **100** |

## Deductions
- SELinux disabled anywhere: **-20 marks**
- Passwords committed to Git: **-10 marks**
- Services not auto-starting: **-5 per service**

## Student Details
- Name: ___________________
- Roll Number: ___________________
- Batch: ___________________
