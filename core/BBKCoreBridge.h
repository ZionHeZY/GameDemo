#ifndef BBK_CORE_BRIDGE_H
#define BBK_CORE_BRIDGE_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#define BBK_LCD_WIDTH  159
#define BBK_LCD_HEIGHT 96

#ifdef __cplusplus
extern "C" {
#endif

// Boot emulator with BIOS directory (containing gam4980/8.BIN and gam4980/E.BIN).
// Pass gamData == NULL to boot directly into the BBK 4980 system menu.
bool bbk_boot(const char *biosParentDir, const uint8_t *gamData, size_t gamSize);

// Advance one 60Hz frame and write 159x96 RGBA8888 pixels into outRGBA.
void bbk_step_frame(uint32_t *outRGBA);

// Send a single BBK hardware keycode (0x00..0x3b).
void bbk_send_key(uint8_t keyCode);

// Set or clear a held key (triggers immediate press + repeat while held).
void bbk_set_hold_key(uint8_t keyCode, bool down);

// Release all held keys.
void bbk_clear_keys(void);

// 0: Classic Grey, 1: Retro Green, 2: Ice Blue, 3: Warm Paper
void bbk_set_theme(int themeIndex);

// Set LCD ghosting frames (0 = crisp no ghosting, 6..15 = authentic LCD)
void bbk_set_ghosting(uint8_t frames);

// Set CPU speed multiplier (1.0, 2.0, 4.0)
void bbk_set_speed(float rate);

// Save/Load instant emulator state
size_t bbk_state_size(void);
bool bbk_save_state(uint8_t *outBuf, size_t capacity);
bool bbk_load_state(const uint8_t *buf, size_t size);

// Access persistent in-game Flash Save RAM (0x14000 bytes)
const uint8_t *bbk_get_sram(size_t *outSize);
void bbk_set_sram(const uint8_t *data, size_t size);

// True if the running game requested shutdown via BRK
bool bbk_is_shutdown(void);

#ifdef __cplusplus
}
#endif

#endif /* BBK_CORE_BRIDGE_H */
