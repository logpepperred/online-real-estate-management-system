/**
 * EstateHub - Client-side UI & Validation Enhancements
 */
document.addEventListener('DOMContentLoaded', () => {
    // 1. Navbar scroll shadow
    const navbar = document.querySelector('.eh-navbar');
    if (navbar) {
        const toggleShadow = () => {
            navbar.classList.toggle('scrolled', window.scrollY > 12);
        };
        window.addEventListener('scroll', toggleShadow, { passive: true });
        toggleShadow();
    }

    // 2. Property Detail Gallery Switcher
    const mainImage = document.getElementById('galleryMainImage');
    const mainCaption = document.getElementById('galleryMainCaption');
    const thumbs = document.querySelectorAll('.eh-gallery-thumb');
    if (mainImage && thumbs.length > 0) {
        thumbs.forEach(thumb => {
            thumb.addEventListener('click', () => {
                const nextSrc = thumb.getAttribute('data-full-src');
                const nextCaption = thumb.getAttribute('data-caption') || '';
                if (nextSrc) {
                    mainImage.style.opacity = '0.45';
                    setTimeout(() => {
                        mainImage.src = nextSrc;
                        if (mainCaption) {
                            mainCaption.textContent = nextCaption;
                        }
                        mainImage.style.opacity = '1';
                    }, 120);
                }
                thumbs.forEach(t => t.classList.remove('active'));
                thumb.classList.add('active');
            });
        });
    }

    // 3. Enforce today as minimum date on appointment date pickers
    const dateInputs = document.querySelectorAll('input[type="date"][data-min-today="true"]');
    if (dateInputs.length > 0) {
        const todayIso = new Date().toISOString().split('T')[0];
        dateInputs.forEach(input => {
            input.setAttribute('min', todayIso);
            if (!input.value) {
                input.value = todayIso;
            }
        });
    }

    // 4. Auto-dismiss success alerts after 6 seconds
    document.querySelectorAll('.alert-success[data-auto-dismiss="true"]').forEach(alertEl => {
        setTimeout(() => {
            if (window.bootstrap && bootstrap.Alert) {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alertEl);
                bsAlert.close();
            }
        }, 6000);
    });
});
