(function (language, css, colors, from, to) {
    'use strict';
    var style;
    function reject(reason) {
        if (style && style.parentNode) style.parentNode.removeChild(style);
        return {ok: false, reason: reason};
    }
    function normalized(value) { return value.replace(/\s+/g, ' ').trim(); }
    function visible(element) {
        if (!element.getClientRects().length || !normalized(element.innerText || '')) return false;
        for (var node = element; node && node.nodeType === 1; node = node.parentElement) {
            var computed = getComputedStyle(node);
            if (computed.display === 'none' || computed.visibility !== 'visible' ||
                Number(computed.opacity) === 0 || parseFloat(computed.fontSize) === 0) return false;
        }
        var rect = element.getBoundingClientRect();
        return rect.width > 0 && rect.height > 0;
    }
    try {
        var oldStyle = document.getElementById('c1-style');
        if (oldStyle) oldStyle.remove();
        // ES uses left-aligned paragraphs (some sections have no align attribute), EN the
        // archive's Word-export MsoNormal blocks, PT ordinary paragraphs in a legacy table.
        var selectors = {es: 'p[align="left"], p:not([align])', en: 'p.MsoNormal', pt: 'p'};
        if (!selectors[language] || !Number.isInteger(from) || !Number.isInteger(to) ||
            from < 1 || to > 2865 || from > to) return reject('SCRIPT_ERROR');
        if (!colors || !['canvas', 'text', 'link'].every(function (key) {
            return typeof colors[key] === 'string' && /^#[0-9a-f]{6}$/i.test(colors[key]);
        })) return reject('SCRIPT_ERROR');
        var blocks = Array.prototype.filter.call(document.querySelectorAll(selectors[language]), function (element) {
            var match = /^\s*§?\s*(\d{1,4})(?!\d)(?:[\s.:]|$)/.exec(element.textContent || '');
            return match && Number(match[1]) >= from && Number(match[1]) <= to;
        });
        if (!blocks.length) return reject('NO_PARAGRAPHS');
        // The bundled CSS intentionally contains only flat, ordinary rules. Check every
        // selector before altering the live DOM; a new Vatican layout falls back unchanged.
        var rules = css.match(/[^{}]+\{[^{}]*\}/g);
        if (!rules || !rules.length || rules.some(function (rule) {
            var selector = rule.substring(0, rule.indexOf('{')).trim();
            return !selector || !document.querySelector(selector);
        })) return reject('SELECTOR_EMPTY');
        if (blocks.some(function (block) { return !visible(block); })) return reject('TEXT_HIDDEN');
        var before = blocks.map(function (block) { return normalized(block.innerText); });
        var bodyBefore = normalized(document.body.innerText);
        style = document.createElement('style');
        style.id = 'c1-style';
        style.textContent = ':root{--c1-canvas:' + colors.canvas + ';--c1-text:' + colors.text +
            ';--c1-link:' + colors.link + ';}\n' + css;
        document.head.appendChild(style);
        if (!style.sheet || style.sheet.cssRules.length !== rules.length + 1) return reject('SCRIPT_ERROR');
        if (blocks.some(function (block, index) {
            return !visible(block) || normalized(block.innerText) !== before[index];
        }) || normalized(document.body.innerText) !== bodyBefore) return reject('TEXT_HIDDEN');
        return {ok: true};
    } catch (_) {
        return reject('SCRIPT_ERROR');
    }
})
