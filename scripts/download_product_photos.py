#!/usr/bin/env python3
"""Download real repair-tool product photos and normalize them to PNG resources."""
from io import BytesIO
from pathlib import Path
from urllib.request import Request, urlopen
from PIL import Image

DEST = Path("src/main/resources/com/mycompany/fixit/images")
PHOTOS = {
    "screwdriver-kit.png": "https://cart-products.cdn.ifixit.com/cart-products/CDEfZPcFPEOWRjBm.large",
    "wrist-strap.png": "https://cart-products.cdn.ifixit.com/cart-products/CpoKoGagOIcQLPvM.large",
    "esd-mat.png": "https://cart-products.cdn.ifixit.com/cart-products/NM1KBFqojtaB1Igi.large",
    "spudger-set.png": "https://cart-products.cdn.ifixit.com/cart-products/jKJMCmV2PwL5JmEA.large",
    "parts-tray.png": "https://cart-products.cdn.ifixit.com/cart-products/xe2tWdmD14WfKdFS.large",
    "multimeter.png": "https://cart-products.cdn.ifixit.com/cart-products/dHrHd34jgh4d6OTs.large",
    "crimping-tool.png": "https://guide-images.cdn.ifixit.com/igi/L2YGlPajdPNwbbvb.medium",
    "cable-tester.png": "https://guide-images.cdn.ifixit.com/igi/tljNdF5eZHg1vJnE.medium",
    "thermal-paste.png": "https://cdn.shopify.com/s/files/1/0045/4092/4007/files/EcuGgU2pGBPrMnUi.jpg?v=1746196991&width=3840",
    "air-duster.png": "https://cart-products.cdn.ifixit.com/cart-products/EHoMABpwHBnUiZQT.large",
}

DEST.mkdir(parents=True, exist_ok=True)
for filename, url in PHOTOS.items():
    request = Request(url, headers={"User-Agent": "FixIT-educational-project/1.0"})
    with urlopen(request, timeout=35) as response:
        payload = response.read()
    image = Image.open(BytesIO(payload))
    image.load()
    if image.width < 250 or image.height < 180:
        raise RuntimeError(f"{filename}: source image resolution is too small ({image.size})")
    image.convert("RGB").save(DEST / filename, format="PNG", optimize=True)
    print(f"Saved {filename}: {image.width}x{image.height}")
