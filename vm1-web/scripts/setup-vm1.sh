#!/bin/bash
# ============================================================
# ShopTrack — VM1 Automated Setup Script
# Run as root on RHEL 8 or 9
# Usage: bash setup-vm1.sh
# ============================================================
set -euo pipefail

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'
info()  { echo -e "${GREEN}[INFO]${NC}  $1"; }
warn()  { echo -e "${YELLOW}[WARN]${NC}  $1"; }
error() { echo -e "${RED}[ERROR]${NC} $1"; exit 1; }

[[ $EUID -ne 0 ]] && error "Run this script as root: sudo bash setup-vm1.sh"

info "=== ShopTrack VM1 Setup Starting ==="

# ── Step 1: Install packages ─────────────────────────────────
info "Installing httpd, mod_ssl, postfix..."
dnf install -y httpd mod_ssl postfix

# ── Step 2: Generate self-signed TLS cert ────────────────────
info "Generating self-signed TLS certificate..."
if [[ ! -f /etc/pki/tls/certs/shoptrack.crt ]]; then
    openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
        -keyout /etc/pki/tls/private/shoptrack.key \
        -out    /etc/pki/tls/certs/shoptrack.crt \
        -subj "/CN=shoptrack.local/O=ShopTrack Capstone/C=IN" 2>/dev/null
    chmod 600 /etc/pki/tls/private/shoptrack.key
    info "TLS certificate generated at /etc/pki/tls/certs/shoptrack.crt"
else
    warn "TLS cert already exists, skipping generation"
fi

# ── Step 3: Deploy Apache config ─────────────────────────────
info "Deploying Apache vhost configuration..."
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cp "$SCRIPT_DIR/../apache-conf/shoptrack.conf" /etc/httpd/conf.d/shoptrack.conf

# ── Step 4: Create invoice directory ─────────────────────────
info "Creating invoice output directory..."
mkdir -p /var/www/invoices
chown -R apache:apache /var/www/invoices
chmod 755 /var/www/invoices

# ── Step 5: SELinux configuration ────────────────────────────
info "Configuring SELinux..."
# Allow Apache to make outbound network connections (required for reverse proxy)
setsebool -P httpd_can_network_connect 1
# Allow Apache to relay through network
setsebool -P httpd_can_network_relay 1
# Set correct context on invoice directory
semanage fcontext -a -t httpd_sys_content_t "/var/www/invoices(/.*)?" 2>/dev/null || \
semanage fcontext -m -t httpd_sys_content_t "/var/www/invoices(/.*)?" 2>/dev/null || true
restorecon -Rv /var/www/invoices

# ── Step 6: Test Apache config ───────────────────────────────
info "Testing Apache configuration..."
apachectl configtest || error "Apache config has errors. Fix before continuing."

# ── Step 7: Enable and start Apache ──────────────────────────
info "Enabling and starting httpd..."
systemctl enable --now httpd

# ── Step 8: Configure firewalld ──────────────────────────────
info "Configuring firewalld..."
firewall-cmd --permanent --add-service=http
firewall-cmd --permanent --add-service=https
# Allow SMTP only from VM2 (the app server)
firewall-cmd --permanent --add-rich-rule='rule family="ipv4" source address="192.168.1.20/32" port port="25" protocol="tcp" accept'
firewall-cmd --reload

# ── Step 9: Deploy Postfix config ────────────────────────────
info "Deploying Postfix configuration..."
cp "$SCRIPT_DIR/../postfix-conf/main.cf" /etc/postfix/main.cf

# ── Step 10: SASL password prompt ────────────────────────────
warn "IMPORTANT: You must create the SASL password file manually."
warn "This file is NOT in git for security reasons."
echo ""
echo "  Run these commands to set up Gmail relay:"
echo "  ─────────────────────────────────────────"
echo "  echo '[smtp.gmail.com]:587 you@gmail.com:YOUR_APP_PASSWORD' \\"
echo "    > /etc/postfix/sasl_passwd"
echo "  postmap /etc/postfix/sasl_passwd"
echo "  chmod 600 /etc/postfix/sasl_passwd /etc/postfix/sasl_passwd.db"
echo ""

# ── Step 11: Enable Postfix ──────────────────────────────────
info "Enabling Postfix..."
systemctl enable --now postfix

# ── Final verification ───────────────────────────────────────
echo ""
info "=== VM1 Setup Complete ==="
echo ""
echo "  Verification commands:"
echo "  ─────────────────────────────────────────────────────"
echo "  apachectl configtest"
echo "  systemctl status httpd postfix"
echo "  curl -Ik https://shoptrack.local/api/products"
echo "  sestatus | grep 'Current mode'"
echo "  firewall-cmd --list-all"
echo ""
echo "  Expected: SELinux = enforcing, httpd = active, postfix = active"
echo ""
