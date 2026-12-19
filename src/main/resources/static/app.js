
const grid = document.getElementById('slotGrid');
const message = document.getElementById('message');
const availableCount = document.getElementById('availableCount');

async function loadSlots() {
    try {
        const response = await fetch('/api/slots');

        if (!response.ok) {
            throw new Error('Unable to fetch parking slots');
        }

        const slots = await response.json();

        grid.innerHTML = '';

        slots.forEach(slot => {
            const card = document.createElement('article');
            card.className = `slot ${slot.occupied ? 'occupied' : ''}`;

            card.innerHTML = `
                <strong>${escapeHtml(slot.slotNumber)}</strong>
                <span>${slot.occupied ? 'Occupied' : 'Available'}</span>

                ${slot.occupied
                    ? `<span>${escapeHtml(slot.vehicleNumber || '')} · ${escapeHtml(slot.ownerName || '')}</span>
                       <button type="button" data-release="${slot.id}">Release slot</button>`
                    : '<span>Ready to book</span>'}
            `;

            grid.appendChild(card);
        });

        availableCount.textContent =
            slots.filter(slot => !slot.occupied).length;

    } catch (error) {
        console.error('Error loading slots:', error);
        message.textContent = 'Unable to load parking slots.';
    }
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, char => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    })[char]);
}

document.getElementById('bookingForm').addEventListener('submit', async event => {
    event.preventDefault();

    const request = {
        ownerName: document.getElementById('ownerName').value.trim(),
        vehicleNumber: document.getElementById('vehicleNumber').value.trim()
    };

    const response = await fetch('/api/slots/book', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(request)
    });

    if (!response.ok) {
        message.textContent = 'Could not book a slot. Check the details.';
        return;
    }

    const booked = await response.json();

    message.textContent =
        `Success! Your vehicle is booked in ${booked.slotNumber}.`;

    event.target.reset();
    await loadSlots();
});

grid.addEventListener('click', async event => {
    const button = event.target.closest('button[data-release]');

    if (!button) return;

    const response = await fetch(
        `/api/slots/${button.dataset.release}`,
        {method: 'DELETE'}
    );

    if (response.ok) {
        message.textContent = 'Parking slot released successfully.';
        await loadSlots();
    } else {
        message.textContent = 'Unable to release this slot.';
    }
});

document.getElementById('refreshButton').addEventListener('click', loadSlots);

loadSlots();
