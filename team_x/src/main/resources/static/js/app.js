// ============================================================
// MAISONHOME — Premium Home Goods Store Lebanon
// Complete JS Enhancements v2.0
// ============================================================

document.addEventListener('DOMContentLoaded', () => {

    // ============================================================
    // SCROLL PROGRESS BAR
    // ============================================================
    initScrollProgress();

    // ============================================================
    // NAVBAR SCROLL EFFECT
    // ============================================================
    const navbar = document.querySelector('.navbar');
    if (navbar) {
        window.addEventListener('scroll', () => {
            navbar.classList.toggle('scrolled', window.scrollY > 30);
        });
        // Trigger on load
        if (window.scrollY > 30) navbar.classList.add('scrolled');
    }

    // ============================================================
    // MOBILE HAMBURGER MENU
    // ============================================================
    initMobileMenu();

    // ============================================================
    // BACK TO TOP BUTTON
    // ============================================================
    initBackToTop();

    // ============================================================
    // SIZE / VARIANT SELECTOR
    // ============================================================
    initSizeSelector();

    // ============================================================
    // FADE-IN ANIMATION ON SCROLL (Intersection Observer)
    // ============================================================
    initScrollAnimations();

    // ============================================================
    // HERO SLIDER
    // ============================================================
    initHeroSlider();

    // ============================================================
    // MOBILE FILTER TOGGLE
    // ============================================================
    initFilterToggle();

    // ============================================================
    // PRODUCT GALLERY
    // ============================================================
    initProductGallery();

    // ============================================================
    // LIGHTBOX
    // ============================================================
    initLightbox();

    // ============================================================
    // SMOOTH SCROLL FOR ANCHOR LINKS
    // ============================================================
    initSmoothScroll();

    // ============================================================
    // KEYBOARD SHORTCUTS
    // ============================================================
    initKeyboardNav();
});


// ============================================================
// SCROLL PROGRESS BAR
// ============================================================
function initScrollProgress() {
    const progressBar = document.getElementById('scroll-progress');
    if (!progressBar) {
        // Create it
        const bar = document.createElement('div');
        bar.id = 'scroll-progress';
        document.body.prepend(bar);
        updateProgress(bar);
    } else {
        updateProgress(progressBar);
    }
}

function updateProgress(el) {
    window.addEventListener('scroll', () => {
        const scrollTop = window.scrollY;
        const docHeight = document.documentElement.scrollHeight - document.documentElement.clientHeight;
        const scrollPercent = docHeight > 0 ? (scrollTop / docHeight) * 100 : 0;
        el.style.width = scrollPercent + '%';
    });
}


// ============================================================
// MOBILE HAMBURGER MENU
// ============================================================
function initMobileMenu() {
    const navbar = document.querySelector('.navbar');
    const navLinks = document.querySelector('.nav-links');
    if (!navbar || !navLinks) return;

    // Create hamburger button
    const hamburger = document.createElement('button');
    hamburger.className = 'hamburger';
    hamburger.setAttribute('aria-label', 'Toggle menu');
    hamburger.innerHTML = '<span></span><span></span><span></span>';

    // Insert before nav-actions
    const navActions = document.querySelector('.nav-actions');
    if (navActions) {
        navbar.insertBefore(hamburger, navActions);
    } else {
        navbar.appendChild(hamburger);
    }

    hamburger.addEventListener('click', () => {
        hamburger.classList.toggle('active');
        navLinks.classList.toggle('open');
        document.body.style.overflow = navLinks.classList.contains('open') ? 'hidden' : '';
    });

    // Close menu on link click
    navLinks.querySelectorAll('a').forEach(link => {
        link.addEventListener('click', () => {
            hamburger.classList.remove('active');
            navLinks.classList.remove('open');
            document.body.style.overflow = '';
        });
    });

    // Close menu on Escape key
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && navLinks.classList.contains('open')) {
            hamburger.classList.remove('active');
            navLinks.classList.remove('open');
            document.body.style.overflow = '';
        }
    });

    // Close menu on outside click
    document.addEventListener('click', (e) => {
        if (navLinks.classList.contains('open') &&
            !navbar.contains(e.target)) {
            hamburger.classList.remove('active');
            navLinks.classList.remove('open');
            document.body.style.overflow = '';
        }
    });
}


// ============================================================
// BACK TO TOP BUTTON
// ============================================================
function initBackToTop() {
    const btn = document.createElement('button');
    btn.id = 'back-to-top';
    btn.setAttribute('aria-label', 'Back to top');
    btn.innerHTML = '↑';
    document.body.appendChild(btn);

    window.addEventListener('scroll', () => {
        if (window.scrollY > 400) {
            btn.classList.add('visible');
        } else {
            btn.classList.remove('visible');
        }
    });

    btn.addEventListener('click', () => {
        window.scrollTo({ top: 0, behavior: 'smooth' });
    });
}


// ============================================================
// SIZE / VARIANT SELECTOR
// ============================================================
function initSizeSelector() {
    document.querySelectorAll('.size-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            const selector = btn.closest('.size-selector');
            if (selector) {
                selector.querySelectorAll('.size-btn').forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
            }
            const variantInput = document.getElementById('variantId');
            if (variantInput && btn.dataset.variantId) {
                variantInput.value = btn.dataset.variantId;
            }
        });
    });
}


// ============================================================
// FADE-IN ANIMATION ON SCROLL
// ============================================================
function initScrollAnimations() {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

    document.querySelectorAll('.product-card, .category-card, .stat-card, .feature-item').forEach(el => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        el.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
        observer.observe(el);
    });
}


// ============================================================
// HERO SLIDER
// ============================================================
function initHeroSlider() {
    const hero = document.getElementById('heroSlider');
    if (!hero) return;

    const slides = hero.querySelectorAll('.hero-slide');
    const dots = hero.querySelectorAll('.hero-dot');
    const prevBtn = hero.querySelector('.hero-arrow--prev');
    const nextBtn = hero.querySelector('.hero-arrow--next');

    if (slides.length < 2) return;

    let currentIndex = 0;
    let autoPlayTimer = null;
    const AUTO_PLAY_INTERVAL = 6000;

    function goToSlide(index) {
        if (index < 0) index = slides.length - 1;
        if (index >= slides.length) index = 0;

        slides.forEach((slide, i) => {
            slide.classList.remove('hero-slide--active');
            if (i === index) {
                slide.classList.add('hero-slide--active');
            }
        });

        dots.forEach((dot, i) => {
            dot.classList.toggle('hero-dot--active', i === index);
        });

        currentIndex = index;
    }

    function nextSlide() { goToSlide(currentIndex + 1); }

    function prevSlide() { goToSlide(currentIndex - 1); }

    function startAutoPlay() {
        stopAutoPlay();
        autoPlayTimer = setInterval(nextSlide, AUTO_PLAY_INTERVAL);
    }

    function stopAutoPlay() {
        if (autoPlayTimer) {
            clearInterval(autoPlayTimer);
            autoPlayTimer = null;
        }
    }

    dots.forEach((dot, i) => {
        dot.addEventListener('click', () => {
            goToSlide(i);
            startAutoPlay();
        });
    });

    if (prevBtn) {
        prevBtn.addEventListener('click', () => {
            prevSlide();
            startAutoPlay();
        });
    }

    if (nextBtn) {
        nextBtn.addEventListener('click', () => {
            nextSlide();
            startAutoPlay();
        });
    }

    // Touch / swipe support
    let touchStartX = 0;
    let touchEndX = 0;

    hero.addEventListener('touchstart', (e) => {
        touchStartX = e.changedTouches[0].screenX;
        stopAutoPlay();
    }, { passive: true });

    hero.addEventListener('touchend', (e) => {
        touchEndX = e.changedTouches[0].screenX;
        const diff = touchStartX - touchEndX;
        if (Math.abs(diff) > 50) {
            if (diff > 0) nextSlide();
            else prevSlide();
        }
        startAutoPlay();
    }, { passive: true });

    // Keyboard navigation
    document.addEventListener('keydown', (e) => {
        if (e.key === 'ArrowLeft') {
            prevSlide();
            startAutoPlay();
        } else if (e.key === 'ArrowRight') {
            nextSlide();
            startAutoPlay();
        }
    });

    // Pause on hover
    hero.addEventListener('mouseenter', stopAutoPlay);
    hero.addEventListener('mouseleave', startAutoPlay);

    startAutoPlay();
}


// ============================================================
// MOBILE FILTER TOGGLE
// ============================================================
function initFilterToggle() {
    const toggleBtn = document.getElementById('filterToggle');
    const filterPanel = document.getElementById('filterPanel');
    if (!toggleBtn || !filterPanel) return;

    toggleBtn.addEventListener('click', () => {
        filterPanel.classList.toggle('filters-panel--open');
        toggleBtn.textContent = filterPanel.classList.contains('filters-panel--open') ?
            '✕ ' + (toggleBtn.dataset.closeText || 'Close Filters') :
            '☰ ' + (toggleBtn.dataset.openText || 'Filters');
    });
}


// ============================================================
// PRODUCT GALLERY — Thumbnail Switching
// ============================================================
function initProductGallery() {
    const thumbnails = document.querySelectorAll('.gallery-thumb');
    const mainImg = document.getElementById('mainProductImg');
    if (!thumbnails.length || !mainImg) return;

    thumbnails.forEach(thumb => {
        thumb.addEventListener('click', () => {
            thumbnails.forEach(t => t.classList.remove('active'));
            thumb.classList.add('active');

            const src = thumb.dataset.src;
            const fullsize = thumb.dataset.fullsize;
            const alt = thumb.dataset.alt;
            if (src) {
                mainImg.src = src;
                mainImg.alt = alt || '';
                mainImg.dataset.fullsize = fullsize || src;
            }
        });
    });
}


// ============================================================
// LIGHTBOX — Fullscreen Gallery Modal
// ============================================================
function initLightbox() {
    const mainImg = document.getElementById('mainProductImg');
    const overlay = document.getElementById('lightboxOverlay');
    const lightboxImg = document.getElementById('lightboxImage');
    const captionEl = document.getElementById('lightboxCaption');
    const closeBtn = document.getElementById('lightboxClose');
    const prevBtn = document.getElementById('lightboxPrev');
    const nextBtn = document.getElementById('lightboxNext');
    const thumbnails = document.querySelectorAll('.gallery-thumb');

    if (!mainImg || !overlay || !lightboxImg) return;

    let currentIndex = 0;

    function getImagesArray() {
        const images = [];
        if (thumbnails.length) {
            thumbnails.forEach(t => {
                images.push({
                    src: t.dataset.fullsize || t.dataset.src,
                    alt: t.dataset.alt || ''
                });
            });
        } else {
            images.push({
                src: mainImg.dataset.fullsize || mainImg.src,
                alt: mainImg.alt || ''
            });
        }
        return images;
    }

    function openLightbox(index) {
        const images = getImagesArray();
        if (!images.length) return;
        currentIndex = Math.min(index, images.length - 1);
        showImage(images[currentIndex]);
        overlay.style.display = 'flex';
        document.body.style.overflow = 'hidden';
    }

    function closeLightbox() {
        overlay.style.display = 'none';
        document.body.style.overflow = '';
    }

    function showImage(imgData) {
        lightboxImg.src = imgData.src;
        lightboxImg.alt = imgData.alt;
        if (captionEl) {
            captionEl.textContent = imgData.alt || '';
        }
    }

    function prevImage() {
        const images = getImagesArray();
        currentIndex = (currentIndex - 1 + images.length) % images.length;
        showImage(images[currentIndex]);
    }

    function nextImage() {
        const images = getImagesArray();
        currentIndex = (currentIndex + 1) % images.length;
        showImage(images[currentIndex]);
    }

    mainImg.addEventListener('click', () => {
        const images = getImagesArray();
        if (thumbnails.length) {
            const activeThumb = document.querySelector('.gallery-thumb.active');
            if (activeThumb) {
                const idx = Array.from(thumbnails).indexOf(activeThumb);
                openLightbox(idx);
            } else {
                openLightbox(0);
            }
        } else {
            openLightbox(0);
        }
    });

    if (closeBtn) {
        closeBtn.addEventListener('click', closeLightbox);
    }

    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) {
            closeLightbox();
        }
    });

    if (prevBtn) {
        prevBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            prevImage();
        });
    }

    if (nextBtn) {
        nextBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            nextImage();
        });
    }

    document.addEventListener('keydown', (e) => {
        if (overlay.style.display === 'flex') {
            if (e.key === 'Escape') closeLightbox();
            if (e.key === 'ArrowLeft') prevImage();
            if (e.key === 'ArrowRight') nextImage();
        }
    });
}


// ============================================================
// SMOOTH SCROLL FOR ANCHOR LINKS
// ============================================================
function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', (e) => {
            const targetId = anchor.getAttribute('href');
            if (targetId && targetId.length > 1) {
                const target = document.querySelector(targetId);
                if (target) {
                    e.preventDefault();
                    target.scrollIntoView({ behavior: 'smooth', block: 'start' });
                }
            }
        });
    });
}


// ============================================================
// KEYBOARD SHORTCUTS
// ============================================================
function initKeyboardNav() {
    document.addEventListener('keydown', (e) => {
        // '/' to focus search
        if (e.key === '/' && !['INPUT', 'TEXTAREA', 'SELECT'].includes(e.target.tagName)) {
            e.preventDefault();
            const searchInput = document.querySelector('#filter-search');
            if (searchInput) searchInput.focus();
        }
    });
}