package com.elkingtech.stackrecents.i18n;

import java.util.Locale;

/**
 * Tabla centralizada i18n en Java 11 puro para ElKing StackRecents.
 * Soporta 8 idiomas (es, en, id, pt-BR, ru, zh-CN, hi, ar) más Sistema / Auto.
 * Usa arreglos indexados sin HashMap ni dependencias externas.
 */
public final class UiStrings {
    public static final int LANG_ES = 0;
    public static final int LANG_EN = 1;
    public static final int LANG_ID = 2;
    public static final int LANG_PT_BR = 3;
    public static final int LANG_RU = 4;
    public static final int LANG_ZH_CN = 5;
    public static final int LANG_HI = 6;
    public static final int LANG_AR = 7;
    public static final int LANG_COUNT = 8;

    public static final String[] LANG_CODES = new String[]{
            "es", "en", "id", "pt-BR", "ru", "zh-CN", "hi", "ar"
    };

    public static final String[] LANG_SHORT_CHIPS = new String[]{
            "ES", "EN", "ID", "PT", "RU", "ZH", "HI", "AR"
    };

    // Endónimos nativos para el diálogo selector de idioma.
    public static final String[] LANG_ENDONYMS = new String[]{
            "Español",
            "English",
            "Bahasa Indonesia",
            "Português (Brasil)",
            "Русский",
            "简体中文",
            "हिन्दी",
            "العربية"
    };

    // Índices de claves (exactamente K_COUNT por cada idioma).
    public static final int K_LANG_DIALOG_TITLE = 0;
    public static final int K_LANG_SYSTEM_AUTO = 1;
    public static final int K_ACTION_CLOSE = 2;
    public static final int K_A11Y_ENABLE_MASTER = 3;
    public static final int K_MSG_MASTER_ON = 4;
    public static final int K_MSG_MASTER_OFF = 5;
    public static final int K_UPD_DOWNLOAD_BANNER = 6;
    public static final int K_UPD_CHECKING = 7;
    public static final int K_UPD_OFFLINE_FMT = 8;
    public static final int K_UPD_NEW_AVAIL_FMT = 9;
    public static final int K_UPD_BANNER_FALLBACK = 10;
    public static final int K_UPD_LATEST_FMT = 11;
    public static final int K_UPD_DIALOG_TITLE_FMT = 12;
    public static final int K_UPD_DIALOG_FALLBACK = 13;
    public static final int K_UPD_DOWNLOAD_APK = 14;
    public static final int K_TAB_STACK = 15;
    public static final int K_TAB_CURVE = 16;
    public static final int K_TAB_GLASS = 17;
    public static final int K_TAB_SETTINGS = 18;
    public static final int K_PREVIEW_TITLE = 19;
    public static final int K_PREVIEW_CURRENT = 20;
    public static final int K_PRESET_CLASSIC = 21;
    public static final int K_PRESET_COMPACT = 22;
    public static final int K_PRESET_SOFT = 23;
    public static final int K_PRESET_CUSTOM = 24;
    public static final int K_MSG_PRESET_FMT = 25;
    public static final int K_LAUNCHER_TITLE = 26;
    public static final int K_STATUS_READY = 27;
    public static final int K_STATUS_PENDING = 28;
    public static final int K_SYSTEM_FMT = 29;
    public static final int K_SCOPE_HINT = 30;
    public static final int K_ACTION_COPY_PKG = 31;
    public static final int K_MSG_PKG_COPIED = 32;
    public static final int K_ACTION_LAUNCHER_INFO = 33;
    public static final int K_CURVE_BEHAVIOR_TITLE = 34;
    public static final int K_SW_SYM_TITLE = 35;
    public static final int K_SW_SYM_SUB = 36;
    public static final int K_SW_FADE_TITLE = 37;
    public static final int K_SW_FADE_SUB = 38;
    public static final int K_SW_SMART_TITLE = 39;
    public static final int K_SW_SMART_SUB = 40;
    public static final int K_CURVE_TUNING_TITLE = 41;
    public static final int K_SL_OVERLAP = 42;
    public static final int K_SL_SCALE_STEP = 43;
    public static final int K_SL_MIN_SCALE = 44;
    public static final int K_SL_FADE_STEP = 45;
    public static final int K_MSG_TOGGLE_ON_FMT = 46;
    public static final int K_MSG_TOGGLE_OFF_FMT = 47;
    public static final int K_GLASS_MODES_TITLE = 48;
    public static final int K_GLASS_MODES_DESC = 49;
    public static final int K_MODE_NEUTRAL = 50;
    public static final int K_MODE_FROSTED = 51;
    public static final int K_MODE_CLEAR = 52;
    public static final int K_TELEMETRY_TITLE = 53;
    public static final int K_TEL_RENDERER = 54;
    public static final int K_TEL_THERMAL = 55;
    public static final int K_TEL_ANGLE = 56;
    public static final int K_TEL_MOTION = 57;
    public static final int K_RENDER_AGSL_FULL_FMT = 58;
    public static final int K_RENDER_AGSL_LITE = 59;
    public static final int K_RENDER_FALLBACK_2D = 60;
    public static final int K_RENDER_READY = 61;
    public static final int K_RENDER_NO_AGSL = 62;
    public static final int K_THERMAL_OPTIMAL = 63;
    public static final int K_THERMAL_MODERATE = 64;
    public static final int K_THERMAL_SEVERE = 65;
    public static final int K_ANGLE_PAUSED = 66;
    public static final int K_MOTION_FULL = 67;
    public static final int K_MOTION_BALANCED = 68;
    public static final int K_MOTION_REDUCED = 69;
    public static final int K_GUIDE_TITLE = 70;
    public static final int K_GUIDE_BODY = 71;
    public static final int K_NO_SU_NOTE = 72;
    public static final int K_ACTION_RESET = 73;
    public static final int K_MSG_RESET_DONE = 74;
    public static final int K_SUPPORT_TITLE = 75;
    public static final int K_ACTION_CHECK_UPDATES = 76;
    public static final int K_ACTION_REPORT_BUG = 77;
    public static final int K_ACTION_TELEGRAM = 78;
    public static final int K_ACTION_DONATE = 79;
    public static final int K_BANNER_TAG = 80;
    public static final int K_BANNER_TITLE = 81;
    public static final int K_BANNER_SUB = 82;
    public static final int K_BANNER_CTA = 83;
    public static final int K_COUNT = 84;

    private static final String[] ES = new String[]{
            "Idioma de la app",
            "Sistema / Auto",
            "Cerrar",
            "Activar ElKing StackRecents",
            "StackRecents activado",
            "StackRecents desactivado",
            "DESCARGAR ACTUALIZACIÓN",
            "Buscando actualizaciones...",
            "Sin conexión (%s)",
            "Nueva actualización disponible: %s",
            "Toca abajo para descargar el APK más reciente desde GitHub.",
            "Última versión instalada (%s)",
            "Actualización disponible • %s",
            "Hay una nueva versión disponible en GitHub Releases.",
            "DESCARGAR APK",
            "Pila",
            "Curva",
            "Cristal",
            "Ajustes",
            "VISTA PREVIA DE PILA LÍQUIDA",
            "Actual",
            "iOS Clásico",
            "Compacto",
            "Suave",
            "Personalizado",
            "Preset %s",
            "LAUNCHER DETECTADO",
            "● LSPosed / Vector Activo (XSharedPreferences listo)",
            "● Activa ElKing StackRecents en LSPosed / Vector",
            "Sistema: %s",
            "En Vector/LSPosed activa \"Mostrar apps del sistema\" (menú ⋮) si tu Launcher no aparece en el Scope.",
            "Copiar paquete",
            "Paquete copiado",
            "Info del Launcher",
            "COMPORTAMIENTO DE LA PILA",
            "Modo simétrico centrado",
            "Apagado = apilado iOS hacia la izquierda",
            "Atenuar tarjetas traseras",
            "Oscurecimiento progresivo por profundidad",
            "Transición suave al abrir app",
            "Desapila al expandir una app a pantalla completa",
            "AJUSTES DE CURVA",
            "Superposición horizontal",
            "Reducción por tarjeta",
            "Escala mínima trasera",
            "Atenuación por nivel",
            "%s activado",
            "%s desactivado",
            "MODOS LIQUID GLASS v3.3 (5 MODOS)",
            "Aplica al instante el estilo óptico real de esta interfaz en las tarjetas raíz, dock flotante y vista previa.",
            "Neutral",
            "Frosted",
            "Claro",
            "ESTADO DEL MOTOR ÓPTICO",
            "Renderizador",
            "Gobernador térmico",
            "Sensor especular",
            "Presupuesto de movimiento",
            "AGSL Completo (API %s)",
            "AGSL Lite API 33 (respaldo)",
            "Fallback 2D cacheado",
            "AGSL listo (esperando cuadro)",
            "Fallback 2D (API < 33)",
            "Óptimo",
            "Moderado",
            "Severo",
            "Pausado (térmico)",
            "Completo",
            "Balanceado",
            "Reducido",
            "GUÍA RÁPIDA (ANDROID 13–16)",
            "1. Activa ElKing StackRecents en LSPosed / Vector.\n2. En Scope toca ⋮ > Mostrar apps del sistema y marca tu Launcher.\n3. Toca \"Info del Launcher\" en la pestaña Pila > Forzar detención (sin reiniciar).",
            "Sin permiso 'su' requerido. Todo se aplica mediante XSharedPreferences.",
            "Restablecer predeterminados",
            "Valores restaurados",
            "SOPORTE ELKING TECH",
            "Buscar actualizaciones",
            "Reportar Bug",
            "Canal @ElKingTechSolutions",
            "☕ Donar",
            "ElKing Tech Solutions • SOPORTE & PROYECTOS",
            "¿Necesitas soporte o tienes algún proyecto en mente?",
            "Apps a medida • Módulos Android • Desbrick remoto AMT",
            "ESCRÍBENOS >"
    };

    private static final String[] EN = new String[]{
            "App Language",
            "System / Auto",
            "Close",
            "Enable ElKing StackRecents",
            "StackRecents enabled",
            "StackRecents disabled",
            "DOWNLOAD UPDATE",
            "Checking GitHub...",
            "Offline (%s)",
            "New update available: %s",
            "Tap below to download the latest APK from GitHub.",
            "Latest version installed (%s)",
            "Update available • %s",
            "A new release is available on GitHub Releases.",
            "DOWNLOAD APK",
            "Stack",
            "Curve",
            "Glass",
            "Settings",
            "LIQUID STACK PREVIEW",
            "Current",
            "iOS Classic",
            "Compact",
            "Soft",
            "Custom",
            "Preset %s",
            "DETECTED LAUNCHER",
            "● LSPosed / Vector Active (XSharedPreferences ready)",
            "● Enable ElKing StackRecents inside LSPosed / Vector",
            "System: %s",
            "In Vector/LSPosed, enable \"Show system apps\" (⋮ menu) if your Launcher is hidden in Scope.",
            "Copy package",
            "Package copied",
            "Launcher App Info",
            "STACK BEHAVIOR",
            "Symmetric center deck",
            "Off = classic iOS left-stacked deck",
            "Dim background cards",
            "Progressive fade behind active app",
            "Smooth app-launch transition",
            "Un-stacks automatically as an app opens",
            "CURVE TUNING",
            "Horizontal overlap",
            "Scale step per card",
            "Minimum back scale",
            "Fade step per depth",
            "%s enabled",
            "%s disabled",
            "LIQUID GLASS MODES v3.3 (5 MODES)",
            "Applies the live optical style of this UI across root cards, floating dock, and preview.",
            "Neutral",
            "Frosted",
            "Clear",
            "OPTICAL ENGINE STATUS",
            "Renderer",
            "Thermal governor",
            "Specular sensor",
            "Motion budget",
            "AGSL Full (API %s)",
            "AGSL Lite API 33 (fallback)",
            "Cached 2D Fallback",
            "AGSL ready (awaiting frame)",
            "2D Fallback (API < 33)",
            "Optimal",
            "Moderate",
            "Severe",
            "Paused (thermal)",
            "Full",
            "Balanced",
            "Reduced",
            "QUICK SETUP GUIDE (ANDROID 13–16)",
            "1. Enable ElKing StackRecents inside LSPosed / Vector.\n2. In Scope tap ⋮ > Show system apps and check your Launcher.\n3. Tap \"Launcher App Info\" on the Stack tab > Force Stop (no reboot).",
            "No 'su' permission required. Settings apply through XSharedPreferences.",
            "Reset to Defaults",
            "Defaults restored",
            "ELKING TECH SUPPORT",
            "Check for Updates",
            "Report Bug",
            "Telegram @ElKingTechSolutions",
            "☕ Donate",
            "ElKing Tech Solutions • SUPPORT & PROJECTS",
            "Need support or have a project in mind?",
            "Custom Apps • Android Modules • Remote AMT Unbrick",
            "CONTACT US >"
    };

    private static final String[] ID = new String[]{
            "Bahasa Aplikasi",
            "Sistem / Otomatis",
            "Tutup",
            "Aktifkan ElKing StackRecents",
            "StackRecents aktif",
            "StackRecents nonaktif",
            "UNDUH PEMBARUAN",
            "Memeriksa GitHub...",
            "Luring (%s)",
            "Pembaruan baru tersedia: %s",
            "Ketuk di bawah untuk mengunduh APK terbaru dari GitHub.",
            "Versi terbaru terpasang (%s)",
            "Pembaruan tersedia • %s",
            "Rilis baru tersedia di GitHub Releases.",
            "UNDUH APK",
            "Tumpuk",
            "Kurva",
            "Kaca",
            "Setelan",
            "PRATINJAU TUMPUKAN CAIR",
            "Aktif",
            "iOS Klasik",
            "Ringkas",
            "Lembut",
            "Kustom",
            "Preset %s",
            "LAUNCHER TERDETEKSI",
            "● LSPosed / Vector Aktif (XSharedPreferences siap)",
            "● Aktifkan ElKing StackRecents di LSPosed / Vector",
            "Sistem: %s",
            "Di Vector/LSPosed, aktifkan \"Tampilkan aplikasi sistem\" (menu ⋮) jika Launcher tidak muncul di Scope.",
            "Salin paket",
            "Paket disalin",
            "Info Launcher",
            "PERILAKU TUMPUKAN",
            "Mode simetris tengah",
            "Nonaktif = tumpukan iOS klasik ke kiri",
            "Redupkan kartu belakang",
            "Pudar bertahap di belakang aplikasi aktif",
            "Transisi halus saat buka aplikasi",
            "Buka tumpukan otomatis saat aplikasi diperbesar",
            "SETELAN KURVA",
            "Tumpang tindih horizontal",
            "Pengurangan per kartu",
            "Skala minimum belakang",
            "Tingkat pudar kedalaman",
            "%s aktif",
            "%s nonaktif",
            "MODE LIQUID GLASS v3.3 (5 MODE)",
            "Terapkan gaya optik langsung ke kartu utama, dock melayang, dan pratinjau.",
            "Netral",
            "Frosted",
            "Bening",
            "STATUS MESIN OPTIK",
            "Perender",
            "Pengatur termal",
            "Sensor spekular",
            "Anggaran gerak",
            "AGSL Penuh (API %s)",
            "AGSL Lite API 33 (cadangan)",
            "Fallback 2D cache",
            "AGSL siap (menunggu frame)",
            "Fallback 2D (API < 33)",
            "Optimal",
            "Sedang",
            "Berat",
            "Dijeda (termal)",
            "Penuh",
            "Seimbang",
            "Dikurangi",
            "PANDUAN CEPAT (ANDROID 13–16)",
            "1. Aktifkan ElKing StackRecents di LSPosed / Vector.\n2. Di Scope ketuk ⋮ > Tampilkan aplikasi sistem lalu centang Launcher.\n3. Ketuk \"Info Launcher\" di tab Tumpuk > Paksa berhenti (tanpa reboot).",
            "Tanpa izin 'su'. Pengaturan diterapkan lewat XSharedPreferences.",
            "Reset ke Default",
            "Default dipulihkan",
            "DUKUNGAN ELKING TECH",
            "Periksa Pembaruan",
            "Laporkan Bug",
            "Kanal @ElKingTechSolutions",
            "☕ Donasi",
            "ElKing Tech Solutions • DUKUNGAN & PROYEK",
            "Butuh dukungan atau punya rencana proyek?",
            "Aplikasi Kustom • Modul Android • Unbrick AMT jarak jauh",
            "HUBUNGI KAMI >"
    };

    private static final String[] PT_BR = new String[]{
            "Idioma do app",
            "Sistema / Auto",
            "Fechar",
            "Ativar ElKing StackRecents",
            "StackRecents ativado",
            "StackRecents desativado",
            "BAIXAR ATUALIZAÇÃO",
            "Verificando GitHub...",
            "Sem conexão (%s)",
            "Nova atualização disponível: %s",
            "Toque abaixo para baixar o APK mais recente do GitHub.",
            "Última versão instalada (%s)",
            "Atualização disponível • %s",
            "Há uma nova versão no GitHub Releases.",
            "BAIXAR APK",
            "Pilha",
            "Curva",
            "Vidro",
            "Ajustes",
            "PRÉVIA DA PILHA LÍQUIDA",
            "Atual",
            "iOS Clássico",
            "Compacto",
            "Suave",
            "Personal.",
            "Preset %s",
            "LAUNCHER DETECTADO",
            "● LSPosed / Vector Ativo (XSharedPreferences pronto)",
            "● Ative ElKing StackRecents no LSPosed / Vector",
            "Sistema: %s",
            "No Vector/LSPosed ative \"Mostrar apps do sistema\" (menu ⋮) se o Launcher não aparecer no Scope.",
            "Copiar pacote",
            "Pacote copiado",
            "Info do Launcher",
            "COMPORTAMENTO DA PILHA",
            "Modo simétrico central",
            "Desativado = pilha iOS clássica à esquerda",
            "Escurecer cartões atrás",
            "Desfoque progressivo atrás do app ativo",
            "Transição suave ao abrir app",
            "Desempilha automaticamente ao abrir um app",
            "AJUSTES DE CURVA",
            "Sobreposição horizontal",
            "Redução por cartão",
            "Escala mínima traseira",
            "Atenuação por nível",
            "%s ativado",
            "%s desativado",
            "MODOS LIQUID GLASS v3.3 (5 MODOS)",
            "Aplica na hora o estilo óptico nos cartões raiz, dock flutuante e prévia.",
            "Neutro",
            "Frosted",
            "Claro",
            "ESTADO DO MOTOR ÓPTICO",
            "Renderizador",
            "Controle térmico",
            "Sensor especular",
            "Orçamento de movimento",
            "AGSL Completo (API %s)",
            "AGSL Lite API 33 (reserva)",
            "Fallback 2D em cache",
            "AGSL pronto (aguardando quadro)",
            "Fallback 2D (API < 33)",
            "Ótimo",
            "Moderado",
            "Severo",
            "Pausado (térmico)",
            "Completo",
            "Balanceado",
            "Reduzido",
            "GUIA RÁPIDO (ANDROID 13–16)",
            "1. Ative ElKing StackRecents no LSPosed / Vector.\n2. Em Scope toque ⋮ > Mostrar apps do sistema e marque seu Launcher.\n3. Toque em \"Info do Launcher\" na aba Pilha > Forçar parada (sem reiniciar).",
            "Sem permissão 'su'. As opções usam XSharedPreferences.",
            "Restaurar padrões",
            "Padrões restaurados",
            "SUPORTE ELKING TECH",
            "Verificar atualizações",
            "Reportar Bug",
            "Canal @ElKingTechSolutions",
            "☕ Doar",
            "ElKing Tech Solutions • SUPORTE & PROJETOS",
            "Precisa de suporte ou tem um projeto em mente?",
            "Apps sob medida • Módulos Android • Unbrick AMT remoto",
            "FALE CONOSCO >"
    };

    private static final String[] RU = new String[]{
            "Язык приложения",
            "Система / Авто",
            "Закрыть",
            "Включить ElKing StackRecents",
            "StackRecents включено",
            "StackRecents выключено",
            "СКАЧАТЬ ОБНОВЛЕНИЕ",
            "Проверка GitHub...",
            "Нет сети (%s)",
            "Доступно обновление: %s",
            "Нажмите ниже, чтобы скачать свежий APK с GitHub.",
            "Установлена последняя версия (%s)",
            "Обновление доступно • %s",
            "На GitHub Releases доступна новая версия.",
            "СКАЧАТЬ APK",
            "Стек",
            "Кривая",
            "Стекло",
            "Настр.",
            "ПРЕДПРОСМОТР СТЕКА",
            "Тек.",
            "iOS Классик",
            "Компакт",
            "Мягкий",
            "Свой",
            "Пресет %s",
            "НАЙДЕННЫЙ ЛАУНЧЕР",
            "● LSPosed / Vector активен (XSharedPreferences готов)",
            "● Включите ElKing StackRecents в LSPosed / Vector",
            "Система: %s",
            "В Vector/LSPosed включите «Показать системные приложения» (меню ⋮), если лаунчер скрыт в Scope.",
            "Копировать пакет",
            "Пакет скопирован",
            "О лаунчере",
            "ПОВЕДЕНИЕ СТЕКА",
            "Симметричный центр",
            "Выкл. = классический стек iOS влево",
            "Затемнять задние карточки",
            "Плавное затемнение по глубине",
            "Плавный переход запуска",
            "Раскладывает стек при открытии приложения",
            "НАСТРОЙКА КРИВОЙ",
            "Горизонтальное перекрытие",
            "Шаг масштаба карточки",
            "Мин. масштаб сзади",
            "Затемнение на уровень",
            "%s: включено",
            "%s: выключено",
            "РЕЖИМЫ LIQUID GLASS v3.3 (5)",
            "Мгновенно применяет оптический стиль к карточкам, доку и предпросмотру.",
            "Нейтр.",
            "Frosted",
            "Чистый",
            "СОСТОЯНИЕ ОПТИКИ",
            "Рендерер",
            "Термоконтроль",
            "Датчик бликов",
            "Бюджет анимаций",
            "AGSL Полный (API %s)",
            "AGSL Lite API 33 (резерв)",
            "Кэш 2D Fallback",
            "AGSL готов (ожидание кадра)",
            "2D Fallback (API < 33)",
            "Оптим.",
            "Средн.",
            "Высокий",
            "Пауза (нагрев)",
            "Полный",
            "Баланс",
            "Снижен",
            "БЫСТРЫЙ СТАРТ (ANDROID 13–16)",
            "1. Включите ElKing StackRecents в LSPosed / Vector.\n2. В Scope нажмите ⋮ > Показать системные приложения и выберите лаунчер.\n3. Нажмите «О лаунчере» на вкладке Стек > Остановить (без перезагрузки).",
            "Права 'su' не нужны. Работает через XSharedPreferences.",
            "Сбросить настройки",
            "Настройки сброшены",
            "ПОДДЕРЖКА ELKING TECH",
            "Проверить обновления",
            "Сообщить об ошибке",
            "Канал @ElKingTechSolutions",
            "☕ Поддержать",
            "ElKing Tech Solutions • ПОДДЕРЖКА И ПРОЕКТЫ",
            "Нужна поддержка или есть идея проекта?",
            "Приложения на заказ • Модули Android • Удалённый unbrick AMT",
            "СВЯЗАТЬСЯ >"
    };

    private static final String[] ZH_CN = new String[]{
            "应用语言",
            "系统 / 自动",
            "关闭",
            "启用 ElKing StackRecents",
            "StackRecents 已启用",
            "StackRecents 已禁用",
            "下载更新",
            "正在检查 GitHub...",
            "离线 (%s)",
            "发现新更新：%s",
            "点击下方从 GitHub 下载最新 APK。",
            "已安装最新版本 (%s)",
            "发现更新 • %s",
            "GitHub Releases 上有新版本可用。",
            "下载 APK",
            "堆叠",
            "曲线",
            "玻璃",
            "设置",
            "液态堆叠预览",
            "当前",
            "iOS 经典",
            "紧凑",
            "柔和",
            "自定义",
            "预设 %s",
            "已检测桌面",
            "● LSPosed / Vector 已激活（XSharedPreferences 就绪）",
            "● 请在 LSPosed / Vector 中启用 ElKing StackRecents",
            "系统：%s",
            "如果在 Scope 中看不到桌面，请在 Vector/LSPosed 的 ⋮ 菜单启用“显示系统应用”。",
            "复制包名",
            "包名已复制",
            "桌面应用信息",
            "堆叠行为",
            "对称居中模式",
            "关闭 = iOS 经典向左堆叠",
            "暗化后方卡片",
            "按层级渐进暗化背景卡片",
            "打开应用平滑过渡",
            "应用放大全屏时自动展开堆叠",
            "曲线调整",
            "水平重叠度",
            "每张缩减比例",
            "后方最小缩放",
            "每层暗化步长",
            "%s 已启用",
            "%s 已禁用",
            "LIQUID GLASS 模式 v3.3（5 种）",
            "即时应用到主卡片、悬浮底栏与实时预览。",
            "中性",
            "磨砂",
            "通透",
            "光学引擎状态",
            "渲染器",
            "温控调节",
            "重力高光",
            "动效预算",
            "AGSL 完整版 (API %s)",
            "AGSL Lite API 33（备用）",
            "缓存 2D 回退",
            "AGSL 就绪（等待渲染）",
            "2D 回退 (API < 33)",
            "最佳",
            "适中",
            "偏高",
            "已暂停（温控）",
            "完整",
            "均衡",
            "减弱",
            "快速设置指南（ANDROID 13–16）",
            "1. 在 LSPosed / Vector 中启用 ElKing StackRecents。\n2. 在 Scope 中点击 ⋮ > 显示系统应用，并勾选你的桌面。\n3. 在“堆叠”页点击“桌面应用信息”> 强行停止（无需重启）。",
            "无需 'su' 权限，通过 XSharedPreferences 生效。",
            "恢复默认设置",
            "已恢复默认设置",
            "ELKING TECH 支持",
            "检查更新",
            "报告 Bug",
            "频道 @ElKingTechSolutions",
            "☕ 捐赠",
            "ElKing Tech Solutions • 支持与定制",
            "需要技术支持或有项目想法？",
            "定制应用 • Android 模块 • 远程 AMT 救砖",
            "联系我们 >"
    };

    private static final String[] HI = new String[]{
            "ऐप की भाषा",
            "सिस्टम / ऑटो",
            "बंद करें",
            "ElKing StackRecents चालू करें",
            "StackRecents चालू",
            "StackRecents बंद",
            "अपडेट डाउनलोड करें",
            "GitHub जांच रहा है...",
            "ऑफ़लाइन (%s)",
            "नया अपडेट उपलब्ध: %s",
            "GitHub से नवीनतम APK डाउनलोड करने के लिए नीचे टैप करें।",
            "नवीनतम संस्करण इंस्टॉल है (%s)",
            "अपडेट उपलब्ध • %s",
            "GitHub Releases पर नया संस्करण उपलब्ध है।",
            "APK डाउनलोड करें",
            "स्टैक",
            "कर्व",
            "ग्लास",
            "सेटिंग",
            "लिक्विड स्टैक पूर्वावलोकन",
            "वर्तमान",
            "iOS क्लासिक",
            "कॉम्पैक्ट",
            "सॉफ़्ट",
            "कस्टम",
            "प्रीसेट %s",
            "पहचाना गया लॉन्चर",
            "● LSPosed / Vector सक्रिय (XSharedPreferences तैयार)",
            "● LSPosed / Vector में ElKing StackRecents चालू करें",
            "सिस्टम: %s",
            "यदि Scope में लॉन्चर न दिखे तो Vector/LSPosed (⋮ मेनू) में \"सिस्टम ऐप दिखाएं\" चालू करें।",
            "पैकेज कॉपी करें",
            "पैकेज कॉपी हो गया",
            "लॉन्चर जानकारी",
            "स्टैक व्यवहार",
            "सममित केंद्र मोड",
            "बंद = बाईं ओर क्लासिक iOS स्टैक",
            "पीछे के कार्ड धुंधले करें",
            "सक्रिय ऐप के पीछे क्रमिक धुंधलापन",
            "ऐप खोलते समय स्मूद ट्रांज़िशन",
            "ऐप बड़ा होने पर स्टैक अपने-आप खुलता है",
            "कर्व सेटिंग्स",
            "क्षैतिज ओवरलैप",
            "प्रति कार्ड स्केल कमी",
            "न्यूनतम पिछला स्केल",
            "प्रति स्तर धुंधलापन",
            "%s चालू",
            "%s बंद",
            "LIQUID GLASS मोड v3.3 (5 मोड)",
            "मुख्य कार्ड, फ़्लोटिंग डॉक और पूर्वावलोकन पर लाइव ऑप्टिकल स्टाइल लागू करता है।",
            "न्यूट्रल",
            "Frosted",
            "क्लियर",
            "ऑप्टिकल इंजन स्थिति",
            "रेंडरर",
            "थर्मल नियंत्रक",
            "स्पेक्युलर सेंसर",
            "मोशन बजट",
            "AGSL पूर्ण (API %s)",
            "AGSL Lite API 33 (बैकअप)",
            "कैश्ड 2D फ़ॉलबैक",
            "AGSL तैयार (फ़्रेम प्रतीक्षित)",
            "2D फ़ॉलबैक (API < 33)",
            "उत्तम",
            "मध्यम",
            "उच्च",
            "विराम (थर्मल)",
            "पूर्ण",
            "संतुलित",
            "कम",
            "त्वरित सेटअप गाइड (ANDROID 13–16)",
            "1. LSPosed / Vector में ElKing StackRecents चालू करें।\n2. Scope में ⋮ > सिस्टम ऐप दिखाएं चुनें और अपना लॉन्चर टिक करें।\n3. स्टैक टैब पर \"लॉन्चर जानकारी\" > फ़ोर्स स्टॉप (बिना रीबूट)।",
            "'su' अनुमति की आवश्यकता नहीं। XSharedPreferences द्वारा लागू होता है।",
            "डिफ़ॉल्ट पर रीसेट करें",
            "डिफ़ॉल्ट मान बहाल हुए",
            "ELKING TECH सहायता",
            "अपडेट जांचें",
            "बग रिपोर्ट करें",
            "चैनल @ElKingTechSolutions",
            "☕ दान करें",
            "ElKing Tech Solutions • सहायता और प्रोजेक्ट",
            "सहायता चाहिए या कोई प्रोजेक्ट है?",
            "कस्टम ऐप्स • Android मॉड्यूल • रिमोट AMT अनब्रिक",
            "संपर्क करें >"
    };

    // En árabe se envuelven tokens latinos/versiones/rangos con aisladores BiDi LTR (\u2066...\u2069).
    private static final String[] AR = new String[]{
            "لغة التطبيق",
            "النظام / تلقائي",
            "إغلاق",
            "تفعيل \u2066ElKing StackRecents\u2069",
            "\u2066StackRecents\u2069 مفعّل",
            "\u2066StackRecents\u2069 معطّل",
            "تنزيل التحديث",
            "جارٍ التحقق من \u2066GitHub\u2069...",
            "غير متصل (\u2066%s\u2069)",
            "يتوفر تحديث جديد: \u2066%s\u2069",
            "اضغط أدناه لتنزيل أحدث \u2066APK\u2069 من \u2066GitHub\u2069.",
            "أحدث إصدار مثبت (\u2066%s\u2069)",
            "تحديث متوفر • \u2066%s\u2069",
            "يتوفر إصدار جديد على \u2066GitHub Releases\u2069.",
            "تنزيل \u2066APK\u2069",
            "مكدّس",
            "منحنى",
            "زجاج",
            "إعدادات",
            "معاينة التكديس السائل",
            "الحالي",
            "\u2066iOS\u2069 كلاسيك",
            "مضغوط",
            "ناعم",
            "مخصّص",
            "إعداد مسبق %s",
            "المشغّل المكتشف",
            "● \u2066LSPosed / Vector\u2069 نشط (\u2066XSharedPreferences\u2069 جاهز)",
            "● فعّل \u2066ElKing StackRecents\u2069 داخل \u2066LSPosed / Vector\u2069",
            "النظام: %s",
            "في \u2066Vector/LSPosed\u2069 فعّل \"إظهار تطبيقات النظام\" (قائمة ⋮) إذا كان المشغّل مخفياً في \u2066Scope\u2069.",
            "نسخ الحزمة",
            "تم نسخ الحزمة",
            "معلومات المشغّل",
            "سلوك التكديس",
            "وضع متماثل بالوسط",
            "معطّل = تكديس \u2066iOS\u2069 كلاسيكي لليسار",
            "تعتيم البطاقات الخلفية",
            "تلاشي تدريجي خلف التطبيق النشط",
            "انتقال سلس عند فتح التطبيق",
            "يفكّ التكديس تلقائياً عند تكبير التطبيق",
            "ضبط المنحنى",
            "التداخل الأفقي",
            "نقص الحجم لكل بطاقة",
            "أدنى مقياس خلفي",
            "التعتيم لكل مستوى",
            "%s مفعّل",
            "%s معطّل",
            "أوضاع \u2066Liquid Glass v3.3\u2069 (5 أوضاع)",
            "يطبق النمط البصري فوراً على البطاقات الرئيسية والشريط العائم والمعاينة.",
            "محايد",
            "\u2066Frosted\u2069",
            "شفاف",
            "حالة المحرك البصري",
            "المُصيِّر",
            "التحكم الحراري",
            "مستشعر اللمعان",
            "ميزانية الحركة",
            "\u2066AGSL\u2069 كامل (\u2066API %s\u2069)",
            "\u2066AGSL Lite API 33\u2069 (احتياطي)",
            "وضع \u20662D\u2069 مؤقت",
            "\u2066AGSL\u2069 جاهز (بانتظار الإطار)",
            "وضع \u20662D\u2069 (\u2066API < 33\u2069)",
            "مثالي",
            "متوسط",
            "مرتفع",
            "متوقف (حراري)",
            "كامل",
            "متوازن",
            "مخفّض",
            "دليل الإعداد السريع (\u2066Android 13–16\u2069)",
            "1. فعّل \u2066ElKing StackRecents\u2069 في \u2066LSPosed / Vector\u2069.\n2. في \u2066Scope\u2069 اضغط ⋮ < إظهار تطبيقات النظام وحدد المشغّل.\n3. اضغط \"معلومات المشغّل\" في تبويب مكدّس < إيقاف إجباري (دون إعادة تشغيل).",
            "لا يتطلب صلاحية \u2066su\u2069. يعمل عبر \u2066XSharedPreferences\u2069.",
            "إعادة التعيين إلى الافتراضي",
            "تمت استعادة الافتراضيات",
            "دعم \u2066ElKing Tech\u2069",
            "التحقق من التحديثات",
            "الإبلاغ عن خطأ",
            "قناة \u2066@ElKingTechSolutions\u2069",
            "☕ تبرع",
            "\u2066ElKing Tech Solutions\u2069 • الدعم والمشاريع",
            "هل تحتاج دعماً أو لديك فكرة مشروع؟",
            "تطبيقات مخصصة • وحدات \u2066Android\u2069 • إصلاح \u2066AMT\u2069 عن بُعد",
            "تواصل معنا <"
    };

    private static final String[][] TABLES = new String[][]{
            ES, EN, ID, PT_BR, RU, ZH_CN, HI, AR
    };

    private UiStrings() {}

    public static int indexOf(String langCode) {
        if (langCode == null) return LANG_EN;
        String c = langCode.trim();
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equalsIgnoreCase(c)) return i;
        }
        if ("in".equalsIgnoreCase(c)) return LANG_ID;
        if ("pt".equalsIgnoreCase(c)) return LANG_PT_BR;
        if ("zh".equalsIgnoreCase(c)) return LANG_ZH_CN;
        return LANG_EN;
    }

    public static String shortChip(String storedCode) {
        if (storedCode == null || "auto".equalsIgnoreCase(storedCode)) {
            return "AUTO";
        }
        return LANG_SHORT_CHIPS[indexOf(storedCode)];
    }

    public static String get(int langIdx, int key) {
        int safeLang = (langIdx >= 0 && langIdx < LANG_COUNT) ? langIdx : LANG_EN;
        if (key < 0 || key >= K_COUNT) return "";
        return TABLES[safeLang][key];
    }

    public static String fmt(int langIdx, int key, Object... args) {
        return String.format(Locale.US, get(langIdx, key), args);
    }

    /** Aísla tokens técnicos latinos en árabe para evitar desorden BiDi. */
    public static String isolateIfArabic(int langIdx, String value) {
        if (value == null) return "";
        return (langIdx == LANG_AR) ? ("\u2066" + value + "\u2069") : value;
    }
}
