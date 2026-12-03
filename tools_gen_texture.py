import zlib, struct
W=H=32
px=[[(0,0,0,0)]*W for _ in range(H)]
def rect(x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): px[y][x]=c
D=(24,92,38,255); G=(58,160,72,255); L=(110,205,118,255); B=(238,226,170,255); BD=(190,170,100,255)
# lower stack, offset bills for a bundle look
rect(3,10,28,26,D); rect(4,11,27,25,G); rect(4,11,27,12,L)
rect(2,7,27,23,D);  rect(3,8,26,22,G);  rect(3,8,26,9,L)
for x in range(6,24,4): px[15][x]=L; px[16][x]=L
# paper band
rect(10,6,19,24,BD); rect(11,7,18,23,B)
# '$' 5x7
glyph=["..#..",".####","#.#..",".###.","..#.#","####.","..#.."]
for j,row in enumerate(glyph):
    for i,ch in enumerate(row):
        if ch=='#': px[11+j*1+ (0)][13+i]=D
raw=b''.join(b'\x00'+b''.join(bytes(p) for p in row) for row in px)
def chunk(t,d):
    c=struct.pack('>I',len(d))+t+d
    return c+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
png=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',W,H,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(raw,9))+chunk(b'IEND',b'')
open('src/main/resources/assets/cashmod/textures/entity/cash.png','wb').write(png)
