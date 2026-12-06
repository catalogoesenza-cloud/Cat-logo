/* Firebase Cloud Messaging Service Worker for WIDAX GROUP Admin Push Alerts */
/* eslint-disable no-undef */
importScripts('https://www.gstatic.com/firebasejs/11.1.0/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/11.1.0/firebase-messaging-compat.js');

const urlParams = new URL(self.location.href).searchParams;
const apiKey = urlParams.get('apiKey') || '';
const appId = urlParams.get('appId') || '';

if (apiKey && appId && typeof firebase !== 'undefined') {
  try {
    if (!firebase.apps.length) {
      firebase.initializeApp({
        apiKey,
        authDomain: 'gen-lang-client-0228797117.firebaseapp.com',
        projectId: 'gen-lang-client-0228797117',
        messagingSenderId: '795899178884',
        appId,
      });
    }
    const messaging = firebase.messaging();
    messaging.onBackgroundMessage((payload) => {
      const data = payload?.data || {};
      const notif = payload?.notification || {};
      const title = notif.title || data.title || 'WIDAX GROUP · Alerta Admin';
      const body = notif.body || data.body || 'Nuevo evento registrado en ventas o inventario.';
      const category = (data.category || data.type || 'INVENTORY').toUpperCase();

      self.registration.showNotification(title, {
        body,
        icon: './assets/widax-group-logo.jpg',
        badge: './assets/widax-group-logo.jpg',
        tag: `widax-${category}-${Date.now()}`,
        data: {
          route: 'admin',
          category,
          sku: data.sku || '',
          company: data.company || '',
        },
      });
    });
  } catch (err) {
    // Wait until client passes full Firebase Web App config
  }
}

self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  event.waitUntil(
    self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clientsList) => {
      for (const client of clientsList) {
        if ('focus' in client) {
          client.postMessage({ type: 'WIDAX_OPEN_ADMIN_ALERTS', data: event.notification.data || {} });
          return client.focus();
        }
      }
      if (self.clients.openWindow) {
        return self.clients.openWindow('./#admin');
      }
      return undefined;
    })
  );
});
