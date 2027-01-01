# Places that the TV downloads

Every `.place` file here is one distant place. A TV with version 1.5 or later looks here once a day, downloads what is new, and keeps it, so it also works offline. Adding a place needs no new version of the app.

## Add or change a place
1. Write `name.place` in this folder. The name is 2 to 24 small letters and digits. `prague.place` is a full example
2. Run `launcher/places.sh`. It checks every file the way the TV does, says which line is wrong, and writes `index.json`
3. Merge both to `main`. That publishes them at launcher.gor84.com/places

To take a place away, delete its file and run `places.sh` again. TVs drop it after their next look, when the app restarts.

A file is only a drawing. It can do sums and draw shapes, and nothing else: it has no way to reach the network, other files or the rest of the app. Each one is checked against the list before it is kept, and every loop has a fixed length, so a file that would take too long to draw is refused.

If the format ever needs something older apps can't read, `FORMAT` in `Sheet.java` goes up. Older apps then skip those files and keep what they have.

## The file
One statement on a line. A line that ends with a comma goes on in the next one. `//` starts a note.

```
name en Prague                       // in the settings; English is a must, the app knows he ar ru fr es de it pt too
caption en Prague, Czechia           // under the row of apps
flag 470, 222, 17                    // left, top and height; a fourth number, 0 to 1, hides it
cloth it                             // a flag the app knows, or "cloth" and a drawing 60 by 40, up to "end"
B = 331                              // a name for a number that never changes

def tree x, y, s                     // something to draw more than once; comes before what uses it
  disc lit(#4e7448, .2), x, y, s
end

part boat -25, -12, 25, 4            // painted beforehand, then moved about: left, top, right, bottom
  rect lit(#f4f2ec, .05), -24, -3, 48, 6
end

paint                                // the still picture; drawn again when the light has changed
  sea B, #5f8a92, .2
  for i 12                           // i is 0 to 11
    tree 40 + i * 30 + rnd(i) * 9, B - 6, 8
  end
  each x, h in 100, 20, 140, 35      // a small table, two at a time
    rect lit(#a89c8e, .2), x, B - h, 10, h
  end
end

live                                 // what moves; drawn 30 times a second, so keep it small
  part boat, cross(1.6, 330, 640), B + 15
end

behind                               // optional: what moves on the sky, behind the still picture
end
```

Also: `x = ...` sets a name inside a block, and `if ... else ... end` chooses. A sum may use `+ - * / %`, brackets and `< > <= >= == !=`, which give 1 or 0.

**The screen** is 1000 wide and 562.5 high. The still picture starts at 112 from the top. The near hill covers what is lower than about 345 to 355, the cabin stands from 580 to 760, and the clock is above it, so the place itself belongs between 60 and 560.

## Numbers that change
| | |
|---|---|
| `night` `day` `grey` `dark` `rain` `gold` `wind` | 0 to 1: how dark, cloudy, stormy, rainy, golden or windy it is |
| `lamp` | 0 to 1: how brightly lamps burn |
| `side` | 0 for sun from the right to 1 from the left |
| `hour` | 0 to 24 |
| `t` `air` `drift` | seconds, and two clocks that run faster in the wind. Only in `live` and `behind` |

## Functions
- `sin cos abs floor sqrt exp min max pow lerp(a, b, t) clamp(v, low, high) smooth(v)`, and `pi` and `tau`
- `rnd(n)`: 0 to 1, always the same for the same n
- `pick(test, a, b)`: a when the test is not 0
- `cross(speed, from, width)`: something that crosses the view again and again
- `bend(x)`: how far trees lean in the wind

Colours are `#rrggbb`. **`lit(colour, distance)`** is the one that makes a place live: it gives the colour in the light of this hour and weather, and fades it into the haze, from 0 for near to 1 for far. Use it for everything that isn't a light. A third number makes it see-through.

- `mix(a, b, t)` `dim(colour, f)` `alpha(colour, a)` `over(under, light)` `warm(a)`
- `glass(on, colour, distance, a)`: a window, lit after dark when `on` is not 0

## Shapes
In `paint`, `part`, `cloth` and `def`. `k` is a colour and `d` a distance. A radius may be followed by a second one in `disc`.

| | |
|---|---|
| `rect k, x, y, w, h` | `disc k, x, y, r` |
| `ring k, line, x, y, r` | `seg k, line, x, y, x, y, ...` |
| `poly k, x, y, x, y, x, y, ...` | `star k, x, y, r` |
| `cap k, x, y, rx, ry`: the top of an oval | `door k, x, y, w, h`: round on top |
| `two k, x, y, w, h, d, share`: a wall seen at its corner | `pane on, x, y, w, h, d`: a small window |
| `dome x, y, r, h, k, d` | `onion x, y, r, h, k, d` |
| `ground k, y, height, seed` | `sea y, k, d` |
| `peak x, y, base, left, right, seed, d, snow, rough` | `rock x, y, base, w, seed, d, k, green, moss, sharp, lean` |
| `pine x, y, size, k` | `pole x, y, height, base`: for the flag |
| `lamp x, y, r` | `shine x, y, r, k, a`: a glow |
| `veil x, y, rx, ry, a`: mist | |

Any outline: `path`, then `move x, y` `line x, y` `quad` `cubic` `arc x, y, rx, ry, from, to` `close`, then `fill k`, `holes k`, `stroke k, line`, `fade x, y, x, y, k, k` or `erase`.

Up to an `end`: `push x, y, degrees, sx, sy` moves, turns and sizes what is inside; `window left, top, right, bottom` shows only what is within; `inside` does that with the last path.

In `live` and `behind`: `rect` `disc` `seg` `shine` `veil` `push` `window`, and

| | |
|---|---|
| `part name, x, y` or `part name, x, y, degrees, sx, sy, a` | `birds x, y, n` |
| `glints y, from, to`: sun on water | `glitter y, from, to, n, k`: lamps in water |
| `spark k, a, x, y, w, h` | `beam x, y, h, x, top, bottom, k, a` |
