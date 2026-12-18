#include "BBKCoreBridge.h"
#include "libretro.c"

static char g_bios_parent_dir[512] = {0};
static bool g_shutdown = false;
static bool g_booted = false;
static int g_theme_index = 0; // Default to Auspice Paper Ink
static uint8_t g_ghosting = 4;
static float g_speed = 1.0f;
static uint32_t g_frame_counter = 0;

// Held key state for smooth D-pad walking
static int g_held_key = -1;
static int g_held_frames = 0;

static void apply_local_theme(void)
{
    switch (g_theme_index) {
        case 0: // 宣纸墨 (Auspice Light: warm rice paper + deep ink)
            vars.lcd_bg = 0xef5b; // ~#ECEAD8
            vars.lcd_fg = 0x18c3; // ~#1C1918
            break;
        case 1: // 玄墨白 (Auspice Dark: inverted obsidian + warm ivory)
            vars.lcd_bg = 0x18a3; // ~#191716
            vars.lcd_fg = 0xded9; // ~#DFDACB
            break;
        case 2: // 怀旧绿 (Classic BBK reflective green LCD)
            vars.lcd_bg = 0x96e1;
            vars.lcd_fg = 0x0882;
            break;
        case 3: // 冰蓝光 (Classic EL blue backlight)
            vars.lcd_bg = 0x7eff;
            vars.lcd_fg = 0x0967;
            break;
        default:
            vars.lcd_bg = 0xef5b;
            vars.lcd_fg = 0x18c3;
            break;
    }
    vars.lcd_ghosting = g_ghosting;
    vars.cpu_rate = g_speed;
    vars.timer_rate = g_speed;
    vars.key_pressed_input_min_interval = 0;
}

static bool bridge_environ_cb(unsigned cmd, void *data)
{
    switch (cmd) {
        case RETRO_ENVIRONMENT_GET_SYSTEM_DIRECTORY: {
            const char **dir = (const char **)data;
            *dir = g_bios_parent_dir;
            return true;
        }
        case RETRO_ENVIRONMENT_SHUTDOWN:
            g_shutdown = true;
            return true;
        case RETRO_ENVIRONMENT_GET_VARIABLE_UPDATE: {
            bool *updated = (bool *)data;
            *updated = false;
            return true;
        }
        case RETRO_ENVIRONMENT_GET_VARIABLE:
            return false;
        default:
            return false;
    }
}

static void bridge_video_cb(const void *data, unsigned width, unsigned height, size_t pitch)
{
    (void)data;
    (void)width;
    (void)height;
    (void)pitch;
}

static void bridge_input_poll_cb(void) {}

static int16_t bridge_input_state_cb(unsigned port, unsigned device, unsigned index, unsigned id)
{
    (void)port;
    (void)device;
    (void)index;
    (void)id;
    return 0;
}

static void bridge_audio_sample_cb(int16_t left, int16_t right)
{
    (void)left;
    (void)right;
}

bool bbk_boot(const char *biosParentDir, const uint8_t *gamData, size_t gamSize)
{
    if (!biosParentDir) return false;
    snprintf(g_bios_parent_dir, sizeof(g_bios_parent_dir), "%s", biosParentDir);

    g_shutdown = false;
    g_booted = false;
    g_frame_counter = 0;
    g_held_key = -1;
    g_held_frames = 0;

    memset(fa, 0, sizeof(fa));
    memset(fb, 0, sizeof(fb));

    retro_set_environment(bridge_environ_cb);
    retro_set_video_refresh(bridge_video_cb);
    retro_set_audio_sample(bridge_audio_sample_cb);
    retro_set_input_poll(bridge_input_poll_cb);
    retro_set_input_state(bridge_input_state_cb);

    retro_init();
    if (g_shutdown) {
        return false;
    }

    apply_local_theme();

    if (gamData != NULL && gamSize > 0) {
        struct retro_game_info info;
        memset(&info, 0, sizeof(info));
        info.data = gamData;
        info.size = gamSize;
        if (!retro_load_game(&info)) {
            return false;
        }
    } else {
        retro_load_game(NULL);
    }

    g_booted = true;
    return true;
}

static inline uint32_t rgb565_to_rgba8888(uint16_t px)
{
    uint32_t r = ((px >> 11) & 0x1f);
    uint32_t g = ((px >> 5) & 0x3f);
    uint32_t b = (px & 0x1f);
    r = (r << 3) | (r >> 2);
    g = (g << 2) | (g >> 4);
    b = (b << 3) | (b >> 2);
    return (0xffu << 24) | (b << 16) | (g << 8) | r;
}

void bbk_step_frame(uint32_t *outRGBA)
{
    if (!g_booted || g_shutdown) return;

    if (g_held_key >= 0) {
        g_held_frames += 1;
        if (g_held_frames >= 12 && ((g_held_frames - 12) % 4 == 0)) {
            sys_keydown((uint8_t)g_held_key);
        }
    }

    retro_run();

    g_frame_counter += 1;
    if (g_frame_counter % 60 == 0) {
        sys_rtc();
    }

    if (outRGBA) {
        for (int y = 0; y < LCD_HEIGHT; y++) {
            const uint16_t *srcRow = fb + y * (LCD_WIDTH + 1);
            uint32_t *dstRow = outRGBA + y * LCD_WIDTH;
            for (int x = 0; x < LCD_WIDTH; x++) {
                dstRow[x] = rgb565_to_rgba8888(srcRow[x]);
            }
        }
    }
}

void bbk_send_key(uint8_t keyCode)
{
    if (!g_booted || g_shutdown) return;
    sys_keydown(keyCode);
}

void bbk_set_hold_key(uint8_t keyCode, bool down)
{
    if (!g_booted || g_shutdown) return;
    if (down) {
        if (g_held_key != (int)keyCode) {
            g_held_key = (int)keyCode;
            g_held_frames = 0;
            sys_keydown(keyCode);
        }
    } else {
        if (g_held_key == (int)keyCode) {
            g_held_key = -1;
            g_held_frames = 0;
        }
    }
}

void bbk_clear_keys(void)
{
    g_held_key = -1;
    g_held_frames = 0;
}

void bbk_set_theme(int themeIndex)
{
    g_theme_index = themeIndex;
    apply_local_theme();
}

void bbk_set_ghosting(uint8_t frames)
{
    g_ghosting = frames;
    apply_local_theme();
}

void bbk_set_speed(float rate)
{
    if (rate < 0.25f) rate = 0.25f;
    if (rate > 8.0f) rate = 8.0f;
    g_speed = rate;
    apply_local_theme();
}

size_t bbk_state_size(void)
{
    return retro_serialize_size();
}

bool bbk_save_state(uint8_t *outBuf, size_t capacity)
{
    size_t needed = retro_serialize_size();
    if (!g_booted || !outBuf || capacity < needed) return false;
    return retro_serialize(outBuf, needed);
}

bool bbk_load_state(const uint8_t *buf, size_t size)
{
    size_t needed = retro_serialize_size();
    if (!g_booted || !buf || size < needed) return false;
    g_shutdown = false;
    memset(fa, 0, sizeof(fa));
    return retro_unserialize(buf, needed);
}

const uint8_t *bbk_get_sram(size_t *outSize)
{
    if (outSize) {
        *outSize = retro_get_memory_size(RETRO_MEMORY_SAVE_RAM);
    }
    return (const uint8_t *)retro_get_memory_data(RETRO_MEMORY_SAVE_RAM);
}

void bbk_set_sram(const uint8_t *data, size_t size)
{
    size_t maxSize = retro_get_memory_size(RETRO_MEMORY_SAVE_RAM);
    uint8_t *dst = (uint8_t *)retro_get_memory_data(RETRO_MEMORY_SAVE_RAM);
    if (!dst || !data || size == 0) return;
    if (size > maxSize) size = maxSize;
    memcpy(dst, data, size);
}

bool bbk_is_shutdown(void)
{
    return g_shutdown;
}
