// Scripts del sitio, van en archivo aparte por la Content-Security-Policy
document.addEventListener('DOMContentLoaded', () => {
    // Color de cada banner, viene desde la BD
    document.querySelectorAll('.marca[data-color], .muestra-color[data-color]').forEach(el => {
        el.style.setProperty('--color-marca', el.dataset.color);
    });

    // En el registro el nombre de la empresa solo se pide para cuentas de empresa
    const bloqueEmpresa = document.querySelector('[data-solo-empresa]');
    if (bloqueEmpresa) {
        const radios = document.querySelectorAll('input[name="tipo"]');
        const mostrar = () => {
            const tipo = document.querySelector('input[name="tipo"]:checked');
            bloqueEmpresa.hidden = !tipo || tipo.value !== 'EMPRESA';
        };
        radios.forEach(r => r.addEventListener('change', mostrar));
        mostrar();
    }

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
