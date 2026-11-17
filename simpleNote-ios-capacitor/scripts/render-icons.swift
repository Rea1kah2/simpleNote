import AppKit
import CoreGraphics
import Foundation

func drawAlmiIcon(size: Int) -> NSBitmapImageRep {
    let rep = NSBitmapImageRep(
        bitmapDataPlanes: nil,
        pixelsWide: size,
        pixelsHigh: size,
        bitsPerSample: 8,
        samplesPerPixel: 4,
        hasAlpha: true,
        isPlanar: false,
        colorSpaceName: .deviceRGB,
        bytesPerRow: 0,
        bitsPerPixel: 0
    )!

    NSGraphicsContext.saveGraphicsState()
    NSGraphicsContext.current = NSGraphicsContext(bitmapImageRep: rep)
    guard let ctx = NSGraphicsContext.current?.cgContext else {
        fatalError("No CGContext")
    }

    let s = CGFloat(size)
    // Flip coordinates to match SVG top-left origin (0,0 at top-left, 512,512 at bottom-right)
    ctx.translateBy(x: 0, y: s)
    ctx.scaleBy(x: s / 512.0, y: -s / 512.0)

    // 1. Warm Sand Background (#F3ECE1)
    ctx.setFillColor(CGColor(srgbRed: 243/255, green: 236/255, blue: 225/255, alpha: 1.0))
    ctx.fill(CGRect(x: 0, y: 0, width: 512, height: 512))

    // 2. Subtle drop shadow circle
    ctx.setFillColor(CGColor(srgbRed: 28/255, green: 25/255, blue: 23/255, alpha: 0.08))
    ctx.fillEllipse(in: CGRect(x: 256 - 194, y: 260 - 194, width: 388, height: 388))

    // 3. Clipped Circular Medallion (center 256,256, r=192)
    ctx.saveGState()
    ctx.addEllipse(in: CGRect(x: 256 - 192, y: 256 - 192, width: 384, height: 384))
    ctx.clip()

    // Base Emerald (#059669)
    ctx.setFillColor(CGColor(srgbRed: 5/255, green: 150/255, blue: 105/255, alpha: 1.0))
    ctx.fill(CGRect(x: 0, y: 0, width: 512, height: 512))

    // Terracotta Top-Left Segment (#C1440E)
    let terraPath = CGMutablePath()
    terraPath.move(to: CGPoint(x: 40, y: 40))
    terraPath.addLine(to: CGPoint(x: 472, y: 40))
    terraPath.addLine(to: CGPoint(x: 130, y: 472))
    terraPath.addLine(to: CGPoint(x: 40, y: 472))
    terraPath.closeSubpath()
    ctx.setFillColor(CGColor(srgbRed: 193/255, green: 68/255, blue: 14/255, alpha: 1.0))
    ctx.addPath(terraPath)
    ctx.fillPath()

    // Warm Amber Gold Diagonal Bridge Ribbon (#D97706)
    let amberPath = CGMutablePath()
    amberPath.move(to: CGPoint(x: 388, y: 40))
    amberPath.addLine(to: CGPoint(x: 472, y: 40))
    amberPath.addLine(to: CGPoint(x: 472, y: 135))
    amberPath.addLine(to: CGPoint(x: 185, y: 472))
    amberPath.addLine(to: CGPoint(x: 95, y: 472))
    amberPath.closeSubpath()
    ctx.setFillColor(CGColor(srgbRed: 217/255, green: 119/255, blue: 6/255, alpha: 1.0))
    ctx.addPath(amberPath)
    ctx.fillPath()

    // Subtle Inner Rim Highlight
    ctx.setStrokeColor(CGColor(srgbRed: 250/255, green: 247/255, blue: 242/255, alpha: 0.22))
    ctx.setLineWidth(6)
    ctx.strokeEllipse(in: CGRect(x: 256 - 188, y: 256 - 188, width: 376, height: 376))

    ctx.restoreGState()

    // 4. Crisp Negative-Space Monogram "A" in Warm Paper (#FAF7F2)
    let paperColor = CGColor(srgbRed: 250/255, green: 247/255, blue: 242/255, alpha: 1.0)
    ctx.setFillColor(paperColor)

    let aLegs = CGMutablePath()
    aLegs.move(to: CGPoint(x: 256, y: 126))
    aLegs.addLine(to: CGPoint(x: 158, y: 368))
    aLegs.addLine(to: CGPoint(x: 210, y: 368))
    aLegs.addLine(to: CGPoint(x: 256, y: 244))
    aLegs.addLine(to: CGPoint(x: 302, y: 368))
    aLegs.addLine(to: CGPoint(x: 354, y: 368))
    aLegs.closeSubpath()
    ctx.addPath(aLegs)
    ctx.fillPath()

    let crossbar = CGPath(roundedRect: CGRect(x: 196, y: 286, width: 120, height: 32), cornerWidth: 16, cornerHeight: 16, transform: nil)
    ctx.addPath(crossbar)
    ctx.fillPath()

    ctx.fillEllipse(in: CGRect(x: 256 - 10, y: 102 - 10, width: 20, height: 20))

    NSGraphicsContext.restoreGraphicsState()
    return rep
}

func savePNG(_ rep: NSBitmapImageRep, to path: String) throws {
    guard let data = rep.representation(using: .png, properties: [:]) else {
        throw NSError(domain: "IconGen", code: 1)
    }
    try data.write(to: URL(fileURLWithPath: path))
    print("Wrote \(path)")
}

let args = CommandLine.arguments
let outDir = args.count > 1 ? args[1] : "/tmp/almi-icons"
try FileManager.default.createDirectory(atPath: outDir, withIntermediateDirectories: true)

let targets: [(String, Int)] = [
    ("AppIcon.png", 1024),
    ("AppIcon-1024.png", 1024),
    ("AppIcon60x60@2x.png", 120),
    ("AppIcon60x60@3x.png", 180),
    ("AppIcon76x76@2x~ipad.png", 152),
    ("AppIcon83.5x83.5@2x~ipad.png", 167),
    ("icon-512.png", 512),
    ("icon-192.png", 192),
    ("apple-touch-icon.png", 180),
    ("apple-touch-icon-precomposed.png", 180)
]

for (name, px) in targets {
    let rep = drawAlmiIcon(size: px)
    try savePNG(rep, to: "\(outDir)/\(name)")
}
