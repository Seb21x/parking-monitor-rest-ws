// WebSocket Client Application
let socket = null;
let currentZone = null;

// DOM Elements
const connectionStatus = document.getElementById('connectionStatus');
const statusText = document.getElementById('statusText');
const errorAlert = document.getElementById('errorAlert');

const zoneSelectionSection = document.getElementById('zoneSelectionSection');
const zoneSelect = document.getElementById('zoneSelect');
const btnSelectZone = document.getElementById('btnSelectZone');

const dashboardSection = document.getElementById('dashboardSection');
const activeZoneLabel = document.getElementById('activeZoneLabel');
const trackedCountBadge = document.getElementById('trackedCountBadge');
const catalogList = document.getElementById('catalogList');
const trackedPanelList = document.getElementById('trackedPanelList');

// Enable entry button when zone is selected
zoneSelect.addEventListener('change', () => {
    btnSelectZone.disabled = !zoneSelect.value;
});

btnSelectZone.addEventListener('click', () => {
    const selectedZone = zoneSelect.value;
    if (!selectedZone) return;

    currentZone = selectedZone;
    connectWebSocket();
});

function connectWebSocket() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const host = window.location.host; // e.g. localhost:8081
    const wsUrl = `${protocol}//${host}/parking-ws/ws/parking`;

    updateStatus(false, 'Conectando...');
    socket = new WebSocket(wsUrl);

    socket.onopen = () => {
        updateStatus(true, 'Conectado');
        hideError();

        // Send SELECT_ZONE action immediately upon connecting
        socket.send(JSON.stringify({
            action: 'SELECT_ZONE',
            zone: currentZone
        }));

        // Transition UI from Zone Selection to Dashboard
        zoneSelectionSection.classList.add('hidden');
        dashboardSection.classList.remove('hidden');
        activeZoneLabel.textContent = currentZone;
    };

    socket.onmessage = (event) => {
        try {
            const data = JSON.parse(event.data);
            handleServerMessage(data);
        } catch (e) {
            console.error('Failed to parse WebSocket message:', e);
        }
    };

    socket.onclose = () => {
        updateStatus(false, 'Desconectado (Reconectando en 3s...)');
        setTimeout(() => {
            if (currentZone) {
                connectWebSocket();
            }
        }, 3000);
    };

    socket.onerror = (error) => {
        console.error('WebSocket Error:', error);
        showError('Error en la conexión con el servidor WebSocket.');
    };
}

function handleServerMessage(data) {
    if (data.type === 'ZONE_UPDATE') {
        renderCatalog(data.catalog || []);
        renderTrackedPanel(data.trackedParkings || []);
    } else if (data.type === 'ERROR') {
        showError(data.message);
    }
}

function renderCatalog(catalog) {
    catalogList.innerHTML = '';
    if (catalog.length === 0) {
        catalogList.innerHTML = '<p class="empty-text">No hay aparcamientos registrados en esta zona.</p>';
        return;
    }

    catalog.forEach(item => {
        const div = document.createElement('div');
        div.className = `catalog-item ${item.tracked ? 'is-tracked' : ''}`;

        div.innerHTML = `
            <div class="item-info">
                <h4>${escapeHtml(item.name)}</h4>
                <div class="meta">Capacidad total: <strong>${item.totalCapacity}</strong> plazas</div>
                ${item.tracked ? '<span class="tag-tracked">✓ En seguimiento</span>' : ''}
            </div>
            <div>
                ${item.tracked 
                    ? `<button class="btn btn-secondary btn-sm" onclick="sendUntrack('${item.id}')">Retirar</button>`
                    : `<button class="btn btn-primary btn-sm" onclick="sendTrack('${item.id}')">+ Seguir</button>`
                }
            </div>
        `;
        catalogList.appendChild(div);
    });
}

function renderTrackedPanel(trackedList) {
    trackedPanelList.innerHTML = '';
    trackedCountBadge.textContent = `${trackedList.length} en seguimiento`;

    if (trackedList.length === 0) {
        trackedPanelList.innerHTML = '<p class="empty-text">Ningún aparcamiento en seguimiento. Añada uno desde el catálogo para comenzar.</p>';
        return;
    }

    trackedList.forEach(item => {
        const percentage = Math.round((item.availableSpaces / item.totalCapacity) * 100);
        let colorClass = '';
        if (percentage < 20) colorClass = 'danger';
        else if (percentage < 50) colorClass = 'warning';

        const div = document.createElement('div');
        div.className = 'tracked-item';
        div.innerHTML = `
            <div class="tracked-item-header">
                <div>
                    <h3>${escapeHtml(item.name)}</h3>
                    <span class="subtitle">ID: ${item.id}</span>
                </div>
                <button class="btn btn-danger btn-sm" onclick="sendUntrack('${item.id}')">Retirar</button>
            </div>
            <div class="availability-display">
                <span class="avail-number">${item.availableSpaces}</span>
                <span class="avail-label">/ ${item.totalCapacity} plazas disponibles (${percentage}%)</span>
            </div>
            <div class="progress-bar-bg">
                <div class="progress-bar-fill ${colorClass}" style="width: ${percentage}%"></div>
            </div>
            <div class="timestamp">
                <span>🕒 Última actualización:</span>
                <strong>${item.lastUpdated || 'Pendiente'}</strong>
            </div>
        `;
        trackedPanelList.appendChild(div);
    });
}

function sendTrack(parkingId) {
    if (!socket || socket.readyState !== WebSocket.OPEN) return;
    socket.send(JSON.stringify({
        action: 'TRACK',
        parkingId: parkingId
    }));
}

function sendUntrack(parkingId) {
    if (!socket || socket.readyState !== WebSocket.OPEN) return;
    socket.send(JSON.stringify({
        action: 'UNTRACK',
        parkingId: parkingId
    }));
}

function updateStatus(connected, text) {
    const dot = connectionStatus.querySelector('.status-dot');
    dot.className = `status-dot ${connected ? 'connected' : 'disconnected'}`;
    statusText.textContent = text;
}

function showError(msg) {
    errorAlert.textContent = msg;
    errorAlert.classList.remove('hidden');
    setTimeout(hideError, 5000);
}

function hideError() {
    errorAlert.classList.add('hidden');
    errorAlert.textContent = '';
}

function escapeHtml(text) {
    if (!text) return '';
    return text
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}
