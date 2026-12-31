from PIL import Image, ImageDraw, ImageFont

S = 1024
BG = (23, 22, 20)
CREAM = (243, 234, 216)
ORANGE = (232, 106, 44)

img = Image.new("RGB", (S, S), BG)
d = ImageDraw.Draw(img)

serif = "/usr/share/fonts/opentype/noto/NotoSerifCJK-Bold.ttc"
font_big = ImageFont.truetype(serif, 340)
font_small = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 44)

# Vertical characters: 一 on top, 卷 below, slightly left of center
cx = S // 2 - 40
for i, ch in enumerate("一卷"):
    bbox = d.textbbox((0, 0), ch, font=font_big)
    w, h = bbox[2] - bbox[0], bbox[3] - bbox[1]
    y = 150 + i * 370
    d.text((cx - w / 2 - bbox[0], y - bbox[1]), ch, font=font_big, fill=CREAM)

# Thin vertical rule + orange shutter dot on the right
x = cx + 265
d.line([(x, 190), (x, 790)], fill=CREAM, width=4)
r = 26
d.ellipse([x - r, 820 - r, x + r, 820 + r], fill=ORANGE)

# FRAMES letterspaced at bottom left
text = "F R A M E S"
bbox = d.textbbox((0, 0), text, font=font_small)
d.text((cx - (bbox[2] - bbox[0]) / 2 - bbox[0], 905), text, font=font_small, fill=(160, 152, 138))

img.save("/home/hatch/workspace/film-camera/branding/frames-logo-text.png")
print("saved")
