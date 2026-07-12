# ShopTrack — Inventory & Billing System
### RHEL 8/9 Multi-Tier Capstone Project

---

## Architecture

| Tier | VM | IP | Tech Stack |
|------|----|----|------------|
| Web  | VM1 | 192.168.1.10 | Apache httpd 2.4, mod_ssl, Postfix (relay) |
| App  | VM2 | 192.168.1.20 | Java 17, Spring Boot 3.x, Maven |
| DB   | VM3 | 192.168.1.30 | MariaDB 10.x |

**OS:** Red Hat Enterprise Linux 8 or 9 (SELinux enforcing on all VMs)

---

## Repo Structure

```
shoptrack-capstone/
├── vm1-web/
│   ├── apache-conf/shoptrack.conf     ← Apache vhost (reverse proxy + TLS)
│   ├── postfix-conf/main.cf           ← Postfix relay config
│   └── scripts/setup-vm1.sh          ← Automated VM1 provisioning
├── vm2-app/
│   ├── pom.xml                        ← Maven build file
│   └── src/main/java/com/shoptrack/  ← Spring Boot source
│       ├── ShoptrackApplication.java
│       ├── controller/
│       ├── service/
│       ├── model/
│       └── repository/
│   └── src/main/resources/
│       ├── application.properties     ← Uses placeholders, no real passwords
│       └── shoptrack.service          ← systemd unit file
├── vm3-database/
│   ├── schema.sql                     ← Full MariaDB schema + sample data
│   └── scripts/db_backup.sh          ← Daily cron backup script
├── docs/
│   ├── setup-guide.md                 ← Step-by-step deployment guide
│   └── grading-rubric.md             ← 100-mark assessment rubric
└── README.md
```

---

## Provisioning Order

> **Always follow this order. VM2 needs DB running. VM1 needs App running.**

```
VM3 (MariaDB)  →  VM2 (Spring Boot)  →  VM1 (Apache + Postfix)
```

---

## Quick Start

### VM3 — Database
```bash
dnf install mariadb-server -y
systemctl enable --now mariadb
mysql_secure_installation
mysql -u root -p < vm3-database/schema.sql
```

### VM2 — Application
```bash
dnf install java-17-openjdk maven -y
mvn clean package -DskipTests -f vm2-app/pom.xml
cp vm2-app/target/shoptrack.jar /opt/shoptrack/
systemctl enable --now shoptrack
```

### VM1 — Web + Mail
```bash
bash vm1-web/scripts/setup-vm1.sh
```

---

## Verification Commands

```bash
# From VM2 — test REST API
curl http://localhost:8080/api/products

# From any machine — test full stack
curl -k https://shoptrack.local/api/products

# Check SELinux is still enforcing (run on all VMs)
sestatus | grep "Current mode"
```

---

## Student Submission Checklist

- [ ] All 3 VMs provisioned and pingable
- [ ] Apache reverse proxy working with TLS
- [ ] Postfix relay delivering test email
- [ ] REST API CRUD for products working
- [ ] Invoice PDF generated and downloadable
- [ ] Low-stock alert email fires correctly
- [ ] MariaDB port 3306 locked to VM2 IP only
- [ ] SELinux in enforcing mode throughout
- [ ] systemd service survives reboot
- [ ] Backup script runs and compresses dump

---

## Git Commit Convention

```
feat(db):  add MariaDB schema and backup script
feat(app): add Spring Boot inventory REST API
feat(web): add Apache reverse proxy and Postfix relay
docs:      add setup guide and grading rubric
fix(app):  correct JDBC connection pool config
```

---

**Student Name:** ___________________  
**Roll Number:** ___________________  
**Batch:** ___________________  
**Submission Date:** ___________________
