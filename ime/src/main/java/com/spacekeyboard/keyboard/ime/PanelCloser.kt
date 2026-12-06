package com.spacekeyboard.keyboard.ime

internal fun SpaceInputService.closePanels() {
    panel.close()
    emoji.close()
    decor.close()
    translate.close()
    images.close()
    shortcuts.close()
    calculator.close()
    dim.close()
    resize.close()
}
