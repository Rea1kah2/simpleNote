import CoreGraphics
import Foundation
import ImageIO
import UniformTypeIdentifiers

func drawAlmiIcon(size: Int, roundedMask: Bool) -> CGImage? {
    let cs = CGColorSpaceCreateDeviceRGB()
    guard let ctx = CGContext(
        data: nil,
        width: size,
        height: size,
        bitsPerComponent: 8,
        bytesPerRow: 0,
        space: cs,
        bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue
    ) else { return nil }

    let s = CGFloat(size)
    let scale = s / 512.0

    ctx.translateBy(x: 0, y: s)
    ctx.scaleBy(x: scale, y: -scale)

    let warmPaper = CGColor(red: 250.0/255.0, green: 247.0/255.0, blue: 242.0/255.0, alpha: 1.0)
    let borderBeige = CGColor(red: 231.0/255.0, green: 224.0/255.0, blue: 214.0/255.0, alpha: 1.0)
    let terracotta = CGColor(red: 193.0/255.0, green: 68.0/255.0, blue: 14.0/255.0, alpha: 1.0)
    let emerald = CGColor(red: 5.0/255.0, green: 150.0/255.0, blue: 105.0/255.0, alpha: 1.0)

    if roundedMask {
        let rect = CGRect(x: 0, y: 0, width: 512, height: 512)
        let bgPath = CGPath(roundedRect: rect, cornerWidth: 115, cornerHeight: 115, transform: nil)
        ctx.addPath(bgPath)
        ctx.setFillColor(warmPaper)
        ctx.fillPath()

        let borderRect = CGRect(x: 10, y: 10, width: 492, height: 492)
        let borderPath = CGPath(roundedRect: borderRect, cornerWidth: 105, cornerHeight: 105, transform: nil)
        ctx.addPath(borderPath)
        ctx.setStrokeColor(borderBeige)
        ctx.setLineWidth(6)
        ctx.strokePath()
    } else {
        ctx.setFillColor(warmPaper)
        ctx.fill(CGRect(x: 0, y: 0, width: 512, height: 512))
    }

    ctx.setLineCap(.round)
    ctx.setLineJoin(.round)
    ctx.setLineWidth(44)

    let pathA = CGMutablePath()
    pathA.move(to: CGPoint(x: 148, y: 384))
    pathA.addLine(to: CGPoint(x: 240, y: 128))
    pathA.addCurve(to: CGPoint(x: 272, y: 128), control1: CGPoint(x: 247, y: 110), control2: CGPoint(x: 265, y: 110))
    pathA.addLine(to: CGPoint(x: 316, y: 250))
    ctx.addPath(pathA)
    ctx.setStrokeColor(terracotta)
    ctx.strokePath()

    let pathCross = CGMutablePath()
    pathCross.move(to: CGPoint(x: 196, y: 286))
    pathCross.addLine(to: CGPoint(x: 318, y: 286))
    pathCross.addCurve(to: CGPoint(x: 352, y: 314), control1: CGPoint(x: 336, y: 286), control2: CGPoint(x: 346, y: 298))
    pathCross.addLine(to: CGPoint(x: 376, y: 384))
    ctx.addPath(pathCross)
    ctx.setStrokeColor(emerald)
    ctx.strokePath()

    ctx.setFillColor(emerald)
    ctx.fillEllipse(in: CGRect(x: 356 - 22, y: 148 - 22, width: 44, height: 44))

    return ctx.makeImage()
}

func savePNG(_ image: CGImage, to path: String) {
    let url = URL(fileURLWithPath: path)
    guard let dest = CGImageDestinationCreateWithURL(url as CFURL, UTType.png.identifier as CFString, 1, nil) else {
        fatalError("Failed to create destination for \(path)")
    }
    CGImageDestinationAddImage(dest, image, nil)
    if !CGImageDestinationFinalize(dest) {
        fatalError("Failed to finalize PNG for \(path)")
    }
}

let outDir = CommandLine.arguments.count > 1 ? CommandLine.arguments[1] : "/tmp/almi-icons"
try? FileManager.default.createDirectory(atPath: outDir, withIntermediateDirectories: true)
savePNG(drawAlmiIcon(size: 1024, roundedMask: false)!, to: "\(outDir)/AppIcon.png")
savePNG(drawAlmiIcon(size: 120, roundedMask: false)!, to: "\(outDir)/AppIcon60x60@2x.png")
savePNG(drawAlmiIcon(size: 180, roundedMask: false)!, to: "\(outDir)/AppIcon60x60@3x.png")
savePNG(drawAlmiIcon(size: 152, roundedMask: false)!, to: "\(outDir)/AppIcon76x76@2x~ipad.png")
savePNG(drawAlmiIcon(size: 512, roundedMask: true)!, to: "\(outDir)/icon-512.png")
savePNG(drawAlmiIcon(size: 192, roundedMask: true)!, to: "\(outDir)/icon-192.png")
savePNG(drawAlmiIcon(size: 180, roundedMask: false)!, to: "\(outDir)/apple-touch-icon.png")
savePNG(drawAlmiIcon(size: 180, roundedMask: false)!, to: "\(outDir)/apple-touch-icon-precomposed.png")
print("Generated Almi PNG icons in \(outDir)")
