(function () {
    if (window.__igTvInitialized) {
        if (window.__igTv && window.__igTv.notifyRoute) {
            window.__igTv.notifyRoute();
        }
        return;
    }
    window.__igTvInitialized = true;

    const styleId = "ig-tv-injected-style";
    if (!document.getElementById(styleId)) {
        const style = document.createElement("style");
        style.id = styleId;
        style.textContent = `
            html, body {
                background-color: #000000 !important;
            }
            .ig-tv-focus {
                outline: 3px solid #FFFFFF !important;
                outline-offset: 4px !important;
                box-shadow: 0 0 20px rgba(225, 48, 108, 0.65) !important;
                border-radius: 10px !important;
            }
            /* Hide mobile app install upsell banners on TV */
            div[role="banner"],
            a[href*="play.google.com/store/apps"],
            a[href*="apps.apple.com"] {
                display: none !important;
            }
            /* Prevent horizontal overflow from TV viewport scaling */
            body {
                overflow-x: hidden !important;
            }
        `;
        (document.head || document.documentElement).appendChild(style);
    }

    function detectMode(pathname) {
        const p = (pathname || "/").toLowerCase();
        if (p.startsWith("/reel")) return "REELS";
        if (p.startsWith("/stories")) return "STORIES";
        if (p.startsWith("/direct")) return "MESSAGES";
        if (p.startsWith("/explore")) return "EXPLORE";
        return "FEED";
    }

    function findVisibleVideos() {
        return Array.from(document.querySelectorAll("video")).filter((v) => {
            const r = v.getBoundingClientRect();
            return r.height > 80 && r.bottom > 0 && r.top < window.innerHeight;
        });
    }

    function findPrimaryButton(patterns) {
        const nodes = Array.from(
            document.querySelectorAll('button, [role="button"], a[role="link"]')
        ).filter((el) => el.offsetParent !== null);

        for (const regex of patterns) {
            const match = nodes.find((el) => {
                const aria = el.getAttribute("aria-label") || "";
                const svg = el.querySelector("svg[aria-label]");
                const svgLabel = svg ? svg.getAttribute("aria-label") || "" : "";
                return regex.test(aria) || regex.test(svgLabel);
            });
            if (match) return match;
        }
        return null;
    }

    function focusArticleScope() {
        const focused = document.querySelector(".ig-tv-focus");
        if (focused) {
            const article = focused.closest("article");
            if (article) return article;
        }
        const articles = Array.from(document.querySelectorAll("article"));
        const centerY = window.innerHeight / 2;
        return (
            articles.find((a) => {
                const r = a.getBoundingClientRect();
                return r.top <= centerY && r.bottom >= centerY;
            }) || document
        );
    }

    function findScopedButton(scope, patterns) {
        const nodes = Array.from(
            (scope || document).querySelectorAll('button, [role="button"]')
        ).filter((el) => el.offsetParent !== null);

        for (const regex of patterns) {
            const match = nodes.find((el) => {
                const aria = el.getAttribute("aria-label") || "";
                const svg = el.querySelector("svg[aria-label]");
                const svgLabel = svg ? svg.getAttribute("aria-label") || "" : "";
                return regex.test(aria) || regex.test(svgLabel);
            });
            if (match) return match;
        }
        return null;
    }

    window.__igTv = {
        focusIndex: 0,

        notifyRoute() {
            if (window.IgTvBridge && window.IgTvBridge.onRouteChanged) {
                window.IgTvBridge.onRouteChanged(
                    window.location.href,
                    detectMode(window.location.pathname)
                );
            }
            const vids = findVisibleVideos();
            if (vids.length && window.IgTvBridge && window.IgTvBridge.onMediaState) {
                const v = vids[0];
                window.IgTvBridge.onMediaState(!v.paused, !!v.muted);
            }
        },

        stepFeed(delta) {
            const isMessages = (window.location.pathname || "").toLowerCase().startsWith("/direct");
            const selector = isMessages
                ? 'a[href*="/direct/t/"], [role="listitem"], [role="row"]'
                : 'main article, main a[href*="/p/"], main a[href*="/reel/"], main a[href*="/stories/"]';
            const items = Array.from(
                document.querySelectorAll(selector)
            ).filter((el) => {
                const r = el.getBoundingClientRect();
                return el.offsetParent !== null && r.height > 44 && r.width > 70;
            });

            if (!items.length) {
                window.scrollBy({ top: delta * 420, behavior: "smooth" });
                return false;
            }

            document
                .querySelectorAll(".ig-tv-focus")
                .forEach((e) => e.classList.remove("ig-tv-focus"));

            this.focusIndex = Math.max(
                0,
                Math.min(items.length - 1, this.focusIndex + delta)
            );
            const target = items[this.focusIndex];
            target.classList.add("ig-tv-focus");
            target.scrollIntoView({ behavior: "smooth", block: "center" });
            return true;
        },

        stepReel(delta) {
            const btn =
                delta > 0
                    ? findPrimaryButton([/next/i, /down/i])
                    : findPrimaryButton([/previous/i, /prev/i, /up/i]);
            if (btn) {
                btn.click();
                setTimeout(() => this.notifyRoute(), 180);
                return true;
            }
            window.scrollBy({
                top: delta * Math.round(window.innerHeight * 0.92),
                behavior: "smooth"
            });
            setTimeout(() => this.notifyRoute(), 220);
            return true;
        },

        stepStory(delta) {
            const btn =
                delta > 0
                    ? findPrimaryButton([/next/i])
                    : findPrimaryButton([/previous/i, /prev/i]);
            if (btn) {
                btn.click();
                return true;
            }
            return false;
        },

        stepCarousel(delta) {
            const scope = focusArticleScope();
            const btn =
                delta > 0
                    ? findScopedButton(scope, [/next/i])
                    : findScopedButton(scope, [/go back/i, /previous/i, /prev/i]);
            if (btn) {
                btn.click();
                return true;
            }
            return false;
        },

        clickFocusedOrVideo() {
            const focused = document.querySelector(".ig-tv-focus");
            if (focused) {
                const link = focused.matches('a, button, [role="button"]')
                    ? focused
                    : focused.querySelector(
                          'a[href*="/p/"], a[href*="/reel/"], button, [role="button"]'
                      );
                if (link) {
                    link.click();
                    return true;
                }
            }
            return this.togglePlayPause();
        },

        togglePlayPause() {
            const vids = findVisibleVideos();
            if (!vids.length) return false;
            const v = vids[0];
            if (v.paused) {
                v.play().catch(() => {});
            } else {
                v.pause();
            }
            if (window.IgTvBridge && window.IgTvBridge.onMediaState) {
                window.IgTvBridge.onMediaState(!v.paused, !!v.muted);
            }
            return true;
        },

        toggleMute() {
            const scope = focusArticleScope();
            const btn =
                findScopedButton(scope, [/audio/i, /mute/i, /sound/i]) ||
                findPrimaryButton([/audio/i, /mute/i, /sound/i]);
            if (btn) {
                btn.click();
            }
            const vids = findVisibleVideos();
            if (vids.length) {
                if (!btn) vids.forEach((v) => (v.muted = !v.muted));
                if (window.IgTvBridge && window.IgTvBridge.onMediaState) {
                    window.IgTvBridge.onMediaState(!vids[0].paused, !!vids[0].muted);
                }
                return true;
            }
            return !!btn;
        },

        triggerLike() {
            const scope = focusArticleScope();
            const btn =
                findScopedButton(scope, [/^like$/i, /unlike/i]) ||
                findPrimaryButton([/^like$/i, /unlike/i]);
            if (btn) {
                btn.click();
                return true;
            }
            return false;
        },

        triggerSave() {
            const scope = focusArticleScope();
            const btn =
                findScopedButton(scope, [/^save$/i, /remove/i]) ||
                findPrimaryButton([/^save$/i, /remove/i]);
            if (btn) {
                btn.click();
                return true;
            }
            return false;
        },

        openComments() {
            const scope = focusArticleScope();
            const btn =
                findScopedButton(scope, [/comment/i]) ||
                findPrimaryButton([/comment/i]);
            if (btn) {
                btn.click();
                return true;
            }
            return false;
        },

        hasFocusedInput() {
            const el = document.activeElement;
            if (!el) return false;
            const tag = (el.tagName || "").toUpperCase();
            return (
                tag === "INPUT" ||
                tag === "TEXTAREA" ||
                el.isContentEditable === true ||
                el.getAttribute("role") === "textbox"
            );
        },

        blurActiveInput() {
            const el = document.activeElement;
            if (el && typeof el.blur === "function") {
                el.blur();
                return true;
            }
            return false;
        },

        focusSearchInput() {
            const input = document.querySelector(
                'input[placeholder*="Search" i], input[aria-label*="Search" i]'
            );
            if (input) {
                input.focus();
                input.click();
                return true;
            }
            const searchLink = document.querySelector('a[href*="/explore"]');
            if (searchLink) {
                searchLink.click();
                return true;
            }
            return false;
        },

        openOwnProfile() {
            const navLinks = Array.from(document.querySelectorAll('nav a[href]'));
            const profileLink = navLinks.find((a) => {
                const href = a.getAttribute("href") || "";
                const label = (a.getAttribute("aria-label") || a.textContent || "").toLowerCase();
                return label.includes("profile") && href.startsWith("/") && href.length > 1;
            });
            if (profileLink) {
                profileLink.click();
                return true;
            }
            window.location.href = "https://www.instagram.com/accounts/edit/";
            return true;
        }
    };

    const origPushState = history.pushState;
    history.pushState = function () {
        origPushState.apply(this, arguments);
        window.__igTv.focusIndex = 0;
        setTimeout(() => window.__igTv.notifyRoute(), 140);
    };

    const origReplaceState = history.replaceState;
    history.replaceState = function () {
        origReplaceState.apply(this, arguments);
        setTimeout(() => window.__igTv.notifyRoute(), 140);
    };

    window.addEventListener("popstate", () => {
        window.__igTv.focusIndex = 0;
        setTimeout(() => window.__igTv.notifyRoute(), 140);
    });

    window.__igTv.notifyRoute();
})();
