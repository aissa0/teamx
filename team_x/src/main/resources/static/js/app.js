// Navbar scroll effect
document.addEventListener('DOMContentLoaded', () => {
    const navbar = document.querySelector('.navbar');
    if (navbar) {
        window.addEventListener('scroll', () => {
            navbar.classList.toggle('scrolled', window.scrollY > 30);
        });
    }

    // Size selector
    document.querySelectorAll('.size-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            btn.closest('.size-selector').querySelectorAll('.size-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            const variantInput = document.getElementById('variantId');
            if (variantInput) variantInput.value = btn.dataset.variantId;
        });
    });

    // Fade-in animation on scroll
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, { threshold: 0.1 });

    document.querySelectorAll('.product-card, .category-card, .stat-card').forEach(el => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        el.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
        observer.observe(el);
    });

    // Hero Slider
    initHeroSlider();

    // Mobile Filter Toggle
    initFilterToggle();

    // Product Gallery
    initProductGallery();

    // Lightbox
    initLightbox();
});

function initHeroSlider() {
    const hero = document.getElementById('heroSlider');
    if (!hero) return;

    const slides = hero.querySelectorAll('.hero-slide');
    const dots = hero.querySelectorAll('.hero-dot');
    const prevBtn = hero.querySelector('.hero-arrow--prev');
    const nextBtn = hero.querySelector('.hero-arrow--next');

    if (slides.length < 2) return; // No slider needed for single slide

    let currentIndex = 0;
    let autoPlayTimer = null;
    const AUTO_PLAY_INTERVAL = 5000; // 5 seconds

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

    function nextSlide() {
        goToSlide(currentIndex + 1);
    }

    function prevSlide() {
        goToSlide(currentIndex - 1);
    }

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

    // Dot click navigation
    dots.forEach((dot, i) => {
        dot.addEventListener('click', () => {
            goToSlide(i);
            startAutoPlay(); // Reset auto-play timer
        });
    });

    // Arrow navigation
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

    // Start auto-play
    startAutoPlay();
}

function initFilterToggle() {
    const toggleBtn = document.getElementById('filterToggle');
    const filterPanel = document.getElementById('filterPanel');
    if (!toggleBtn || !filterPanel) return;

    toggleBtn.addEventListener('click', () => {
        filterPanel.classList.toggle('filters-panel--open');
        toggleBtn.textContent = filterPanel.classList.contains('filters-panel--open') ? '✕ Close Filters' : '☰ Filters';
    });
}

// ============================================================
// Product Gallery — Thumbnail switching
// ============================================================
function initProductGallery() {
    const thumbnails = document.querySelectorAll('.gallery-thumb');
    const mainImg = document.getElementById('mainProductImg');
    if (!thumbnails.length || !mainImg) return;

    thumbnails.forEach(thumb => {
        thumb.addEventListener('click', () => {
            // Update active thumbnail
            thumbnails.forEach(t => t.classList.remove('active'));
            thumb.classList.add('active');

            // Update main image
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
// Lightbox — Click main image to open full-size modal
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

    // Gather images array for navigation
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
            // Single image fallback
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

    // Open lightbox on main image click
    mainImg.addEventListener('click', () => {
        const images = getImagesArray();
        // Find current index from thumbnails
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

    // Close
    if (closeBtn) {
        closeBtn.addEventListener('click', closeLightbox);
    }

    // Click overlay background to close
    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) {
            closeLightbox();
        }
    });

    // Prev / Next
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

    // Keyboard navigation
    document.addEventListener('keydown', (e) => {
        if (overlay.style.display === 'flex') {
            if (e.key === 'Escape') closeLightbox();
            if (e.key === 'ArrowLeft') prevImage();
            if (e.key === 'ArrowRight') nextImage();
        }
    });
}