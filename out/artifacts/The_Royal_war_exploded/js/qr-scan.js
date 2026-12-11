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
    const stop = () => {
        running = false;
        if (stream) stream.getTracks().forEach(track => track.stop());
        stream = null;
        video.srcObject = null;
        panel.hidden = true;
    };
    button.addEventListener('click', async () => {
        if (!('BarcodeDetector' in window)) {
            panel.hidden = false;
            message.textContent = 'Trình duyệt chưa hỗ trợ quét QR bằng camera. Bạn có thể dùng máy quét QR USB hoặc nhập mã thẻ vào ô tìm kiếm.';
            return;
        }
        try {
            detector = new BarcodeDetector({ formats: ['qr_code'] });
            stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
            video.srcObject = stream;
            await video.play();
            panel.hidden = false;
            running = true;
            message.textContent = 'Đưa mã QR thẻ vào khung hình.';
            const scan = async () => {
                if (!running) return;
                try {
                    const codes = await detector.detect(video);
                    if (codes.length && codes[0].rawValue) {
                        input.value = codes[0].rawValue.trim();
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
