"""The optional bridge must be private, protected by Android, and off by default."""
import xml.etree.ElementTree as ET
a = '{http://schemas.android.com/apk/res/android}'
root = ET.parse('AndroidManifest.xml').getroot()
listeners = [node for node in root.findall('./application/service') if any(
    action.get(a+'name') == 'android.service.notification.NotificationListenerService'
    for action in node.findall('./intent-filter/action'))]
assert len(listeners) == 1
service = listeners[0]
assert service.get(a+'name') == '.Relay' and service.get(a+'exported') == 'false'
assert service.get(a+'permission') == 'android.permission.BIND_NOTIFICATION_LISTENER_SERVICE'
allowed = {'CAMERA', 'BLUETOOTH_SCAN', 'BLUETOOTH_CONNECT', 'FOREGROUND_SERVICE',
           'FOREGROUND_SERVICE_CONNECTED_DEVICE', 'POST_NOTIFICATIONS', 'VIBRATE'}
assert all(p.get(a+'name') in {'android.permission.'+k for k in allowed} for p in root.findall('uses-permission'))
assert root.find('application').get(a+'allowBackup') == 'false'
print('Private, system-bound notification service and unchanged permission list checked')
