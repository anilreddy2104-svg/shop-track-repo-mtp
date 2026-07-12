#!/bin/bash
# ShopTrack — VM3 Automated Setup  |  Run as root on RHEL 8/9
set -euo pipefail
[[ $EUID -ne 0 ]] && echo "Run as root" && exit 1
echo "[INFO] Installing MariaDB..."
dnf install -y mariadb-server
systemctl enable --now mariadb
# Allow remote connections
sed -i '/\[mysqld\]/a bind-address=0.0.0.0' /etc/my.cnf.d/mariadb-server.cnf
systemctl restart mariadb
echo "[INFO] Running schema..."
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
mysql -u root < "$SCRIPT_DIR/../schema.sql"
echo "[INFO] Configuring firewalld (port 3306 from VM2 only)..."
firewall-cmd --permanent --add-rich-rule='rule family="ipv4" source address="192.168.1.20/32" port port="3306" protocol="tcp" accept'
firewall-cmd --reload
echo "[INFO] Setting up backup cron..."
mkdir -p /var/backups/shoptrack /opt/scripts
cp "$SCRIPT_DIR/db_backup.sh" /opt/scripts/ && chmod +x /opt/scripts/db_backup.sh
echo "0 2 * * * root /opt/scripts/db_backup.sh" > /etc/cron.d/shoptrack-backup
echo "[DONE] VM3 setup complete. Run: mysql_secure_installation"
echo "Verify: mysql -u shopapp -p -h 192.168.1.30 shoptrack -e 'SELECT * FROM products;'"
