#!/bin/bash
# ShopTrack — Database Backup Script (VM3, daily 02:00 via cron)
BACKUP_DIR="/var/backups/shoptrack"
DATE=$(date +%Y-%m-%d_%H%M)
FILE="$BACKUP_DIR/shoptrack_$DATE.sql.gz"
mkdir -p "$BACKUP_DIR"
echo "[$(date)] Starting backup..." >> /var/log/shoptrack_backup.log
if mysqldump -u root shoptrack | gzip > "$FILE"; then
    echo "[$(date)] OK: $FILE ($(du -sh "$FILE" | cut -f1))" >> /var/log/shoptrack_backup.log
else
    echo "[$(date)] FAILED" >> /var/log/shoptrack_backup.log; exit 1
fi
find "$BACKUP_DIR" -name "*.sql.gz" -mtime +7 -delete
# Restore: gunzip < BACKUP.sql.gz | mysql -u root shoptrack
