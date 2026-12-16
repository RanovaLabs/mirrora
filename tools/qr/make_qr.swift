// Writes app/src/main/res/drawable/qr_support.xml: the QR code on the About screen.
//   swift tools/qr/make_qr.swift https://ranovalabs.github.io/mirrora/support.html > app/src/main/res/drawable/qr_support.xml
import CoreImage
import Foundation

let url = CommandLine.arguments[1]
let filter = CIFilter(name: "CIQRCodeGenerator")!
filter.setValue(url.data(using: .utf8)!, forKey: "inputMessage")
filter.setValue("M", forKey: "inputCorrectionLevel")
let image = filter.outputImage!
let n = Int(image.extent.width)
var px = [UInt8](repeating: 0, count: n * n * 4)
CIContext(options: [.workingColorSpace: NSNull()]).render(
    image, toBitmap: &px, rowBytes: n * 4, bounds: image.extent, format: .RGBA8, colorSpace: nil)

// Core Image adds a 1-module border; scanners want 4 modules of quiet space.
let pad = 3, size = n + 2 * pad
var path = ""
for y in 0..<n {
    var x = 0
    while x < n {
        if px[(y * n + x) * 4] < 128 {
            var w = 1
            while x + w < n && px[(y * n + x + w) * 4] < 128 { w += 1 }
            path += "M\(x + pad),\(y + pad)h\(w)v1h-\(w)z"
            x += w
        } else { x += 1 }
    }
}
print("""
<?xml version="1.0" encoding="utf-8"?>
<!-- \(url) (made by tools/qr/make_qr.swift) -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="132dp" android:height="132dp"
    android:viewportWidth="\(size)" android:viewportHeight="\(size)">
    <path android:fillColor="#FFFFFF" android:pathData="M0,0h\(size)v\(size)h-\(size)z" />
    <path android:fillColor="#000000" android:pathData="\(path)" />
</vector>
""")
