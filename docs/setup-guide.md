# ShopTrack — Step-by-Step Setup Guide

## Provisioning Order: VM3 → VM2 → VM1

---

## Step 0 — All VMs: Base setup
```bash
hostnamectl set-hostname <vm-hostname>
echo "192.168.1.10  webserver.shoptrack.local" >> /etc/hosts
echo "192.168.1.20  appserver.shoptrack.local" >> /etc/hosts
echo "192.168.1.30  dbserver.shoptrack.local"  >> /etc/hosts
dnf update -y
sestatus   # must show: enforcing
```

## Step 1 — VM3: Database
```bash
bash vm3-database/scripts/setup-vm3.sh
mysql_secure_installation
```
Verify: `mysql -u shopapp -p -h 192.168.1.30 shoptrack -e "SELECT * FROM products;"`

## Step 2 — VM2: Application
```bash
dnf install java-17-openjdk maven -y
useradd -r -s /sbin/nologin shoptrack
mkdir -p /opt/shoptrack /var/shoptrack/invoices /var/log/shoptrack
chown -R shoptrack:shoptrack /opt/shoptrack /var/shoptrack /var/log/shoptrack
mvn clean package -DskipTests -f vm2-app/pom.xml
cp vm2-app/target/shoptrack.jar /opt/shoptrack/
cp vm2-app/src/main/resources/application.properties /opt/shoptrack/
# EDIT: replace DB_HOST, DB_PASS, MAIL_HOST in /opt/shoptrack/application.properties
cp vm2-app/src/main/resources/shoptrack.service /etc/systemd/system/
systemctl daemon-reload && systemctl enable --now shoptrack
```
Verify: `curl http://localhost:8080/api/products`

## Step 3 — VM1: Web + Mail
```bash
bash vm1-web/scripts/setup-vm1.sh
echo "[smtp.gmail.com]:587 you@gmail.com:APP_PASSWORD" > /etc/postfix/sasl_passwd
postmap /etc/postfix/sasl_passwd && chmod 600 /etc/postfix/sasl_passwd
systemctl restart postfix
```
Verify: `curl -k https://shoptrack.local/api/products`

## End-to-End Test
```bash
curl -k https://shoptrack.local/api/products
curl -X POST -k https://shoptrack.local/api/alerts/trigger
sestatus | grep "Current mode"   # run on all 3 VMs
```
