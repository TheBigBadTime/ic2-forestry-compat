from PIL import Image, ImageDraw, ImageChops
B='/home/claude/x/new/assets/forestry/textures/item/bees/default/'
def load(p, tint=None):
    im=Image.open(p).convert('RGBA').crop((0,0,16,16))  # first animation frame
    if tint: 
        im=ImageChops.multiply(im, Image.new('RGBA',im.size,tint+(255,)))
    return im
bee=Image.new('RGBA',(16,16))
for name,tint in [('drone.outline',(96,62,24)),('body1',(0xFF,0xDC,0x16)),('stripes',(0,0,0)),('drone.body2',None)]:
    bee.alpha_composite(load(B+name+'.png',tint))
rubber=load('/home/claude/x/ic2/assets/ic2/textures/item/misc/rubber.png')

S=512
# honeycomb-coloured pixel background
bg=Image.new('RGBA',(32,32),(0,0,0,0))
d=ImageDraw.Draw(bg)
d.rounded_rectangle((0,0,31,31),radius=5,fill=(232,160,32,255),outline=(92,56,16,255))
d.rounded_rectangle((2,2,29,29),radius=3,fill=(250,196,62,255))
logo=bg.resize((S,S),Image.NEAREST)
def place(img,scale,x,y):
    big=img.crop(img.getbbox()); big=big.resize((big.width*scale,big.height*scale),Image.NEAREST)
    shadow=Image.new('RGBA',big.size,(90,52,8,0)); shadow.putalpha(big.getchannel('A').point(lambda a:a*90//255))
    px,py=x-big.width//2,y-big.height//2
    logo.alpha_composite(shadow,(px+14,py+14)); logo.alpha_composite(big,(px,py))
place(bee,24,210,200)
place(rubber,16,380,376)
logo.save('/mnt/user-data/outputs/ic2forestry_logo.png')
