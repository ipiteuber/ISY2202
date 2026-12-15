// Scripts del sitio, van en archivo aparte por la Content-Security-Policy
document.addEventListener('DOMContentLoaded', () => {
    // Color de cada banner, viene desde la BD
    document.querySelectorAll('.marca[data-color]').forEach(el => {
        el.style.setProperty('--color-marca', el.dataset.color);
    });

    document.querySelectorAll('button[data-copiar]').forEach(btn => {
        btn.addEventListener('click', () => {
            navigator.clipboard.writeText(btn.dataset.copiar)
                .then(() => { btn.textContent = 'Enlace copiado'; })
                .catch(() => { btn.textContent = 'No se pudo copiar'; });
        });
    });

    document.querySelectorAll('form[data-confirmar]').forEach(form => {
        form.addEventListener('submit', e => {
            if (!confirm(form.dataset.confirmar)) e.preventDefault();
        });
    });
});
