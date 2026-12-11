window.setupQrScan = function (config) {
    const button = document.getElementById(config.buttonId);
    const panel = document.getElementById(config.panelId);
    const video = document.getElementById(config.videoId);
    const message = document.getElementById(config.messageId);
    const input = document.getElementById(config.inputId);
    const form = document.getElementById(config.formId);
    const stopButton = document.getElementById(config.stopId);
    if (!button || !panel || !video || !input) return;
    let stream = null;
    let running = false;
    let detector = null;
    let jsQrLoader = null;
    const canvas = document.createElement('canvas');
    const ctx = canvas.getContext('2d', { willReadFrequently: true });

    const loadJsQr = () => {
        if (window.jsQR) return Promise.resolve(window.jsQR);
        if (jsQrLoader) return jsQrLoader;
        jsQrLoader = new Promise((resolve, reject) => {
            const script = document.createElement('script');
            script.src = 'https://cdn.jsdelivr.net/npm/jsqr@1.4.0/dist/jsQR.min.js';
            script.onload = () => window.jsQR ? resolve(window.jsQR) : reject(new Error('jsQR unavailable'));
            script.onerror = () => reject(new Error('Không tải được thư viện giải mã QR'));
            document.head.appendChild(script);
        });
        return jsQrLoader;
    };

    const stop = () => {
        running = false;
        if (stream) stream.getTracks().forEach(track => track.stop());
        stream = null;
        video.srcObject = null;
        panel.hidden = true;
    };

    button.addEventListener('click', async () => {
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            panel.hidden = false;
            message.textContent = 'Trình duyệt không hỗ trợ truy cập camera (cần HTTPS hoặc localhost). Bạn có thể dùng máy quét QR USB hoặc nhập mã thẻ.';
            return;
        }
        try {
            panel.hidden = false;
            message.textContent = 'Đang khởi động camera...';
            let useNativeDetector = false;
            if ('BarcodeDetector' in window) {
                try {
                    const formats = typeof BarcodeDetector.getSupportedFormats === 'function'
                        ? await BarcodeDetector.getSupportedFormats() : ['qr_code'];
                    if (formats.includes('qr_code')) {
                        detector = new BarcodeDetector({ formats: ['qr_code'] });
                        useNativeDetector = true;
                    }
                } catch (_) { useNativeDetector = false; }
            }
            if (!useNativeDetector) {
                await loadJsQr();
            }
            try {
                stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: 'environment' } } });
            } catch (_) {
                stream = await navigator.mediaDevices.getUserMedia({ video: true });
            }
            video.srcObject = stream;
            await video.play();
            running = true;
            message.textContent = 'Đưa mã QR thẻ vào khung hình.';
            const scan = async () => {
                if (!running) return;
                try {
                    let rawValue = null;
                    if (useNativeDetector && detector) {
                        const codes = await detector.detect(video);
                        if (codes.length && codes[0].rawValue) rawValue = codes[0].rawValue;
                    } else if (window.jsQR && video.readyState >= 2 && video.videoWidth > 0 && ctx) {
                        canvas.width = video.videoWidth;
                        canvas.height = video.videoHeight;
                        ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
                        const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);
                        const result = window.jsQR(imageData.data, canvas.width, canvas.height, { inversionAttempts: 'dontInvert' });
                        if (result && result.data) rawValue = result.data;
                    }
                    if (rawValue) {
                        input.value = rawValue.trim();
                        stop();
                        if (form) form.requestSubmit();
                        return;
                    }
                } catch (_) { /* Camera frame not ready yet. */ }
                requestAnimationFrame(scan);
            };
            requestAnimationFrame(scan);
        } catch (error) {
            panel.hidden = false;
            message.textContent = 'Không mở được camera. Hãy cấp quyền camera cho trình duyệt hoặc dùng máy quét QR USB.';
        }
    });
    if (stopButton) stopButton.addEventListener('click', stop);
    window.addEventListener('pagehide', stop);
};
