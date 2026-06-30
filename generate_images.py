from pathlib import Path
from PIL import Image, ImageDraw
base = Path('resources/images')
for category in ['burgers','pizza','fries','drinks','icecream','sandwiches','pasta','coffee']:
    (base/category).mkdir(parents=True, exist_ok=True)
items = [
    ('Veg Burger','burgers'),
    ('Cheese Burger','burgers'),
    ('Chicken Burger','burgers'),
    ('Double Patty Burger','burgers'),
    ('Margherita','pizza'),
    ('Farmhouse','pizza'),
    ('Veg Supreme','pizza'),
    ('Cheese Burst','pizza'),
    ('Regular Fries','fries'),
    ('Cheese Fries','fries'),
    ('Peri Peri Fries','fries'),
    ('Coke','drinks'),
    ('Pepsi','drinks'),
    ('Sprite','drinks'),
    ('Fanta','drinks'),
    ('Vanilla','icecream'),
    ('Chocolate','icecream'),
    ('Strawberry','icecream'),
    ('Butterscotch','icecream'),
    ('Club Sandwich','sandwiches'),
    ('Grilled Sandwich','sandwiches'),
    ('Pasta Alfredo','pasta'),
    ('Creamy Pasta','pasta'),
    ('Espresso','coffee'),
    ('Latte','coffee'),
]
for name, category in items:
    img = Image.new('RGB',(160,120),(245,245,245))
    draw = ImageDraw.Draw(img)
    draw.rectangle((0,0,159,119), outline=(255,128,0), width=3)
    draw.text((20,45), name[:12], fill=(255,128,0))
    img.save(base/category/f'{name.lower().replace(" ", "_")}.png')
print('created')
