const path = require("path");
const pptxgen = require("pptxgenjs");

const pptx = new pptxgen();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "Codex";
pptx.company = "长沙民政职业技术学院";
pptx.subject = "校园二手交易平台毕业设计答辩";
pptx.title = "校园二手交易平台-答辩PPT";
pptx.lang = "zh-CN";
pptx.theme = {
  headFontFace: "Microsoft YaHei",
  bodyFontFace: "Microsoft YaHei",
  lang: "zh-CN",
};
pptx.margin = 0;
pptx.defineLayout({ name: "LAYOUT_WIDE", width: 13.333, height: 7.5 });

const S = pptx.shapes;
const W = 13.333;
const H = 7.5;

const C = {
  dark: "173B34",
  ink: "202A25",
  muted: "65736E",
  green: "24735A",
  mint: "DCEFE6",
  mint2: "EEF8F3",
  gold: "F2B84B",
  coral: "D95F4C",
  blue: "2E5EAA",
  paper: "F7F4ED",
  white: "FFFFFF",
  line: "D5DDD5",
};

const font = "Microsoft YaHei";
const shadow = () => ({ type: "outer", color: "000000", opacity: 0.12, blur: 4, offset: 1, angle: 45 });

function addBg(slide, color = C.paper) {
  slide.background = { color };
}

function addFooter(slide, n) {
  slide.addText("校园二手交易平台", {
    x: 0.55,
    y: 7.08,
    w: 2.3,
    h: 0.18,
    fontFace: font,
    fontSize: 7.5,
    color: C.muted,
    margin: 0,
  });
  slide.addText(String(n).padStart(2, "0"), {
    x: 12.35,
    y: 7.04,
    w: 0.45,
    h: 0.24,
    fontFace: font,
    fontSize: 8,
    bold: true,
    align: "right",
    color: C.muted,
    margin: 0,
  });
}

function addHeader(slide, title, kicker, n) {
  slide.addShape(S.RECTANGLE, { x: 0, y: 0, w: 0.22, h: H, fill: { color: C.green }, line: { color: C.green } });
  slide.addText(kicker, {
    x: 0.64,
    y: 0.35,
    w: 2.2,
    h: 0.22,
    fontFace: font,
    fontSize: 8.5,
    color: C.green,
    bold: true,
    charSpacing: 1.2,
    margin: 0,
  });
  slide.addText(title, {
    x: 0.62,
    y: 0.68,
    w: 7.6,
    h: 0.45,
    fontFace: font,
    fontSize: 27,
    color: C.ink,
    bold: true,
    margin: 0,
    breakLine: false,
  });
  addFooter(slide, n);
}

function addCard(slide, x, y, w, h, title, body, opts = {}) {
  const fill = opts.fill || C.white;
  const accent = opts.accent || C.green;
  slide.addShape(S.RECTANGLE, {
    x,
    y,
    w,
    h,
    fill: { color: fill },
    line: { color: opts.line || C.line, transparency: 5 },
    shadow: opts.shadow === false ? undefined : shadow(),
  });
  slide.addShape(S.RECTANGLE, { x, y, w: 0.08, h, fill: { color: accent }, line: { color: accent } });
  slide.addText(title, {
    x: x + 0.25,
    y: y + 0.18,
    w: w - 0.42,
    h: 0.3,
    fontFace: font,
    fontSize: opts.titleSize || 14,
    color: opts.titleColor || C.ink,
    bold: true,
    margin: 0,
  });
  slide.addText(body, {
    x: x + 0.25,
    y: y + 0.62,
    w: w - 0.42,
    h: h - 0.75,
    fontFace: font,
    fontSize: opts.bodySize || 10.5,
    color: opts.bodyColor || C.muted,
    breakLine: false,
    fit: "shrink",
    margin: 0,
    valign: "top",
    paraSpaceAfterPt: 5,
  });
}

function addStat(slide, x, y, w, value, label, color = C.green) {
  slide.addShape(S.ROUNDED_RECTANGLE, {
    x,
    y,
    w,
    h: 1.1,
    rectRadius: 0.08,
    fill: { color: C.white },
    line: { color: C.line },
    shadow: shadow(),
  });
  slide.addText(value, {
    x: x + 0.15,
    y: y + 0.15,
    w: w - 0.3,
    h: 0.42,
    fontFace: "Arial Black",
    fontSize: 26,
    color,
    bold: true,
    align: "center",
    margin: 0,
  });
  slide.addText(label, {
    x: x + 0.15,
    y: y + 0.68,
    w: w - 0.3,
    h: 0.26,
    fontFace: font,
    fontSize: 9,
    color: C.muted,
    align: "center",
    margin: 0,
  });
}

function addCircleIcon(slide, x, y, text, color = C.green) {
  slide.addShape(S.OVAL, { x, y, w: 0.46, h: 0.46, fill: { color }, line: { color } });
  slide.addText(text, {
    x,
    y: y + 0.08,
    w: 0.46,
    h: 0.18,
    fontFace: font,
    fontSize: 9,
    bold: true,
    color: C.white,
    align: "center",
    margin: 0,
  });
}

function addProcess(slide, items, y, colors) {
  const gap = 0.18;
  const w = (11.7 - gap * (items.length - 1)) / items.length;
  items.forEach((item, i) => {
    const x = 0.82 + i * (w + gap);
    const color = colors[i % colors.length];
    slide.addShape(S.RECTANGLE, {
      x,
      y,
      w,
      h: 1.05,
      fill: { color: C.white },
      line: { color: C.line },
      shadow: shadow(),
    });
    slide.addShape(S.OVAL, { x: x + 0.15, y: y + 0.2, w: 0.42, h: 0.42, fill: { color }, line: { color } });
    slide.addText(String(i + 1), {
      x: x + 0.15,
      y: y + 0.29,
      w: 0.42,
      h: 0.12,
      fontFace: "Arial Black",
      fontSize: 7.5,
      color: C.white,
      align: "center",
      margin: 0,
    });
    slide.addText(item, {
      x: x + 0.68,
      y: y + 0.18,
      w: w - 0.82,
      h: 0.55,
      fontFace: font,
      fontSize: 11,
      bold: true,
      color: C.ink,
      fit: "shrink",
      margin: 0,
      valign: "mid",
    });
    if (i < items.length - 1) {
      slide.addShape(S.RIGHT_ARROW, {
        x: x + w - 0.02,
        y: y + 0.42,
        w: 0.2,
        h: 0.22,
        fill: { color: color, transparency: 18 },
        line: { color: color, transparency: 100 },
      });
    }
  });
}

function addMiniTable(slide, x, y, rows, widths) {
  const rowH = 0.4;
  rows.forEach((row, r) => {
    let cx = x;
    row.forEach((cell, c) => {
      const isHead = r === 0;
      slide.addShape(S.RECTANGLE, {
        x: cx,
        y: y + r * rowH,
        w: widths[c],
        h: rowH,
        fill: { color: isHead ? C.green : C.white },
        line: { color: C.line, width: 0.6 },
      });
      slide.addText(cell, {
        x: cx + 0.08,
        y: y + r * rowH + 0.09,
        w: widths[c] - 0.16,
        h: 0.14,
        fontFace: font,
        fontSize: isHead ? 9.5 : 8.6,
        bold: isHead,
        color: isHead ? C.white : C.ink,
        fit: "shrink",
        margin: 0,
        align: "center",
      });
      cx += widths[c];
    });
  });
}

function slide01() {
  const s = pptx.addSlide();
  addBg(s, C.dark);
  s.addShape(S.RECTANGLE, { x: 0, y: 0, w: W, h: H, fill: { color: C.dark }, line: { color: C.dark } });
  s.addShape(S.RECTANGLE, { x: 8.7, y: 0, w: 4.65, h: H, fill: { color: C.mint }, line: { color: C.mint } });
  s.addShape(S.OVAL, { x: 9.42, y: 1.0, w: 2.9, h: 2.9, fill: { color: C.white, transparency: 0 }, line: { color: C.white } });
  s.addShape(S.RECTANGLE, { x: 10.18, y: 1.7, w: 1.35, h: 0.82, fill: { color: C.green }, line: { color: C.green } });
  s.addShape(S.RECTANGLE, { x: 9.9, y: 2.45, w: 1.92, h: 0.18, fill: { color: C.gold }, line: { color: C.gold } });
  s.addShape(S.RECTANGLE, { x: 10.45, y: 1.39, w: 0.8, h: 0.38, fill: { color: C.coral }, line: { color: C.coral } });
  s.addText("校园二手交易平台", {
    x: 0.75,
    y: 1.45,
    w: 6.8,
    h: 0.65,
    fontFace: font,
    fontSize: 38,
    color: C.white,
    bold: true,
    margin: 0,
  });
  s.addText("长沙民政职业技术学院校园场景 · 前后端分离毕业设计答辩", {
    x: 0.8,
    y: 2.28,
    w: 6.75,
    h: 0.34,
    fontFace: font,
    fontSize: 14,
    color: "D6E9DF",
    margin: 0,
  });
  s.addShape(S.RECTANGLE, { x: 0.82, y: 3.05, w: 0.14, h: 1.15, fill: { color: C.gold }, line: { color: C.gold } });
  s.addText("浏览、发布、沟通、下单、评价、举报、后台治理形成完整业务闭环。", {
    x: 1.1,
    y: 3.08,
    w: 5.85,
    h: 0.9,
    fontFace: font,
    fontSize: 17,
    color: C.white,
    bold: true,
    fit: "shrink",
    margin: 0,
  });
  addStat(s, 0.82, 5.12, 1.55, "12", "业务模块", C.gold);
  addStat(s, 2.62, 5.12, 1.55, "18", "交付项", C.green);
  addStat(s, 4.42, 5.12, 1.55, "3", "评审轮次", C.coral);
  addStat(s, 6.22, 5.12, 1.55, "2", "端口架构", C.blue);
  s.addText("答辩PPT", {
    x: 9.35,
    y: 4.65,
    w: 3.05,
    h: 0.42,
    fontFace: "Arial Black",
    fontSize: 25,
    color: C.dark,
    align: "center",
    margin: 0,
  });
  s.addText("Spring Boot + Vue 3 + MySQL", {
    x: 9.35,
    y: 5.18,
    w: 3.05,
    h: 0.25,
    fontFace: font,
    fontSize: 10.5,
    color: C.green,
    align: "center",
    margin: 0,
  });
}

function slide02() {
  const s = pptx.addSlide();
  addBg(s);
  addHeader(s, "项目背景与设计目标", "01 BACKGROUND", 2);
  addCard(s, 0.72, 1.55, 3.65, 2.08, "信息分散", "微信群、线下公告和朋友圈发布难以沉淀，商品信息过期后很难追踪。", { accent: C.coral });
  addCard(s, 4.85, 1.55, 3.65, 2.08, "交易缺少闭环", "缺少统一订单、收货、评价记录，买卖双方后续争议没有可查依据。", { accent: C.gold });
  addCard(s, 8.98, 1.55, 3.65, 2.08, "治理成本高", "商品审核、用户冻结和举报处理分散，管理员无法快速定位风险商品。", { accent: C.blue });
  s.addShape(S.RECTANGLE, { x: 0.72, y: 4.45, w: 11.9, h: 1.38, fill: { color: C.dark }, line: { color: C.dark }, shadow: shadow() });
  s.addText("设计目标", {
    x: 1.02,
    y: 4.78,
    w: 1.15,
    h: 0.28,
    fontFace: font,
    fontSize: 15,
    bold: true,
    color: C.gold,
    margin: 0,
  });
  s.addText("把校园闲置物品交易从“发帖式信息流”升级为“可审核、可下单、可评价、可追溯”的平台化流程。", {
    x: 2.34,
    y: 4.72,
    w: 9.62,
    h: 0.42,
    fontFace: font,
    fontSize: 17,
    bold: true,
    color: C.white,
    margin: 0,
    fit: "shrink",
  });
  s.addText("核心取舍：功能覆盖毕业设计演示主链路，架构保持简洁，避免过度引入复杂状态库和中间件。", {
    x: 2.34,
    y: 5.27,
    w: 9.55,
    h: 0.24,
    fontFace: font,
    fontSize: 10.5,
    color: "D8E6DF",
    margin: 0,
  });
}

function slide03() {
  const s = pptx.addSlide();
  addBg(s, C.white);
  addHeader(s, "需求角色与功能边界", "02 REQUIREMENTS", 3);
  const roles = [
    ["游客", "浏览商品、分类检索、查看详情", C.muted],
    ["学生用户", "发布、收藏、购物车、下单、私信、评价、举报", C.green],
    ["管理员", "商品审核、用户管理、订单查看、举报处理", C.coral],
  ];
  roles.forEach((r, i) => {
    const x = 0.85 + i * 4.13;
    s.addShape(S.ROUNDED_RECTANGLE, {
      x,
      y: 1.5,
      w: 3.55,
      h: 1.6,
      rectRadius: 0.08,
      fill: { color: i === 1 ? C.mint2 : C.paper },
      line: { color: C.line },
      shadow: shadow(),
    });
    addCircleIcon(s, x + 0.25, 1.85, String(i + 1), r[2]);
    s.addText(r[0], { x: x + 0.88, y: 1.76, w: 2.1, h: 0.3, fontFace: font, fontSize: 16, bold: true, color: C.ink, margin: 0 });
    s.addText(r[1], { x: x + 0.88, y: 2.22, w: 2.3, h: 0.44, fontFace: font, fontSize: 9.8, color: C.muted, fit: "shrink", margin: 0 });
  });
  s.addText("需求优先级", {
    x: 0.82,
    y: 4.02,
    w: 1.5,
    h: 0.28,
    fontFace: font,
    fontSize: 16,
    bold: true,
    color: C.ink,
    margin: 0,
  });
  const rows = [
    ["高优先级", "中优先级", "低优先级"],
    ["登录注册、商品、订单、审核", "收藏、购物车、私信、评价、通知、举报", "最近浏览、统计展示、演示优化"],
    ["保证业务主链路可演示", "补齐交易体验和平台治理", "提升完整度和答辩观感"],
  ];
  addMiniTable(s, 0.85, 4.55, rows, [3.5, 4.1, 3.5]);
}

function slide04() {
  const s = pptx.addSlide();
  addBg(s);
  addHeader(s, "交付物完成情况", "03 DELIVERY", 4);
  const items = [
    "功能列表清单",
    "页面白板原型",
    "需求设计文档",
    "三轮评审记录",
    "数据库设计",
    "前后端架构",
    "接口与联调",
    "测试用例文档",
    "产品说明文档",
    "答辩PPT",
  ];
  items.forEach((item, i) => {
    const col = i % 5;
    const row = Math.floor(i / 5);
    const x = 0.78 + col * 2.48;
    const y = 1.55 + row * 1.62;
    s.addShape(S.RECTANGLE, { x, y, w: 2.12, h: 1.1, fill: { color: C.white }, line: { color: C.line }, shadow: shadow() });
    s.addShape(S.OVAL, { x: x + 0.18, y: y + 0.24, w: 0.5, h: 0.5, fill: { color: i % 3 === 0 ? C.green : i % 3 === 1 ? C.gold : C.blue }, line: { color: C.white } });
    s.addText("完", { x: x + 0.18, y: y + 0.34, w: 0.5, h: 0.16, fontFace: font, fontSize: 8, color: C.white, bold: true, align: "center", margin: 0 });
    s.addText(item, { x: x + 0.82, y: y + 0.26, w: 1.05, h: 0.38, fontFace: font, fontSize: 10.5, color: C.ink, bold: true, fit: "shrink", margin: 0 });
  });
  s.addShape(S.RECTANGLE, { x: 0.8, y: 5.05, w: 11.75, h: 0.76, fill: { color: C.mint }, line: { color: C.mint } });
  s.addText("截图任务栏中的 18 个交付节点已对应到代码、SQL、文档、测试记录和 PPT。", {
    x: 1.05,
    y: 5.28,
    w: 10.9,
    h: 0.24,
    fontFace: font,
    fontSize: 13,
    color: C.dark,
    bold: true,
    align: "center",
    margin: 0,
  });
}

function slide05() {
  const s = pptx.addSlide();
  addBg(s, C.white);
  addHeader(s, "系统总体架构", "04 ARCHITECTURE", 5);
  const y = 2.0;
  const boxes = [
    ["Vue 3 前端", "页面组件\napi.js 统一请求\nSession Cookie", C.green],
    ["Spring Boot API", "/api/** REST\nController\n参数校验", C.blue],
    ["业务服务层", "Service\n状态流转\n通知写入", C.gold],
    ["数据访问层", "Mapper\nMyBatis-Plus\n分页查询", C.coral],
    ["MySQL 数据库", "用户 商品 订单\n评价 通知 举报", C.dark],
  ];
  boxes.forEach((b, i) => {
    const x = 0.65 + i * 2.45;
    s.addShape(S.ROUNDED_RECTANGLE, { x, y, w: 1.98, h: 1.58, rectRadius: 0.08, fill: { color: i === 4 ? C.dark : C.paper }, line: { color: b[2] }, shadow: shadow() });
    s.addText(b[0], { x: x + 0.18, y: y + 0.22, w: 1.62, h: 0.28, fontFace: font, fontSize: 12.2, color: i === 4 ? C.white : C.ink, bold: true, align: "center", margin: 0 });
    s.addText(b[1], { x: x + 0.22, y: y + 0.68, w: 1.54, h: 0.58, fontFace: font, fontSize: 8.6, color: i === 4 ? "D9E6DF" : C.muted, align: "center", fit: "shrink", margin: 0 });
    if (i < boxes.length - 1) {
      s.addShape(S.RIGHT_ARROW, { x: x + 2.02, y: y + 0.62, w: 0.36, h: 0.34, fill: { color: b[2] }, line: { color: b[2] } });
    }
  });
  addCard(s, 0.82, 4.58, 3.62, 1.08, "开发期端口", "前端 Vite：5173\n后端 Spring Boot：8081", { accent: C.green, bodySize: 9.8 });
  addCard(s, 4.86, 4.58, 3.62, 1.08, "登录态", "前端携带 credentials\n后端 Session 区分用户和管理员", { accent: C.blue, bodySize: 9.8 });
  addCard(s, 8.9, 4.58, 3.62, 1.08, "部署方式", "前后端可独立运行\n也可将构建产物交给后端托管", { accent: C.gold, bodySize: 9.8 });
}

function slide06() {
  const s = pptx.addSlide();
  addBg(s);
  addHeader(s, "数据库设计与数据建模", "05 DATA MODEL", 6);
  const core = [
    ["user", 0.9, 1.65, C.green],
    ["product", 4.3, 1.65, C.gold],
    ["order", 7.7, 1.65, C.blue],
    ["review", 10.55, 1.65, C.coral],
    ["notification", 2.05, 4.1, C.green],
    ["report", 6.0, 4.1, C.coral],
    ["browse_history", 9.55, 4.1, C.gold],
  ];
  core.forEach(([name, x, y, color]) => {
    s.addShape(S.RECTANGLE, { x, y, w: 2.0, h: 0.82, fill: { color: C.white }, line: { color }, shadow: shadow() });
    s.addText(name, { x: x + 0.15, y: y + 0.26, w: 1.7, h: 0.18, fontFace: "Consolas", fontSize: 10.5, bold: true, color, align: "center", margin: 0 });
  });
  const lines = [
    [2.9, 2.06, 1.4, 0, C.green],
    [6.3, 2.06, 1.4, 0, C.blue],
    [9.7, 2.06, 0.8, 0, C.coral],
    [1.9, 2.48, 1.15, 1.2, C.green],
    [5.1, 2.48, 1.9, 1.2, C.coral],
    [8.4, 2.48, 2.0, 1.2, C.gold],
  ];
  lines.forEach(([x, y, w, h, color]) => s.addShape(S.LINE, { x, y, w, h, line: { color, width: 1.6, beginArrowType: "none", endArrowType: "triangle" } }));
  s.addText("核心约束", { x: 0.86, y: 5.62, w: 1.4, h: 0.24, fontFace: font, fontSize: 13.5, bold: true, color: C.ink, margin: 0 });
  s.addText("学号唯一、购物车/收藏防重复、订单评价一单一次、浏览记录同商品更新时间、举报处理保留管理员备注。", {
    x: 2.1,
    y: 5.58,
    w: 10.3,
    h: 0.28,
    fontFace: font,
    fontSize: 11.5,
    color: C.muted,
    margin: 0,
    fit: "shrink",
  });
}

function slide07() {
  const s = pptx.addSlide();
  addBg(s, C.white);
  addHeader(s, "核心业务流程", "06 FLOW", 7);
  s.addText("发布审核链路", { x: 0.82, y: 1.45, w: 1.7, h: 0.26, fontFace: font, fontSize: 14.5, color: C.ink, bold: true, margin: 0 });
  addProcess(s, ["发布商品", "待审核", "管理员审核", "上架在售", "通知发布者"], 1.92, [C.green, C.gold, C.blue, C.green, C.coral]);
  s.addText("交易评价链路", { x: 0.82, y: 3.58, w: 1.7, h: 0.26, fontFace: font, fontSize: 14.5, color: C.ink, bold: true, margin: 0 });
  addProcess(s, ["创建订单", "付款", "卖家发货", "确认收货", "评价沉淀"], 4.05, [C.blue, C.gold, C.green, C.coral, C.green]);
  s.addShape(S.ROUNDED_RECTANGLE, { x: 9.35, y: 6.16, w: 3.0, h: 0.52, rectRadius: 0.08, fill: { color: C.dark }, line: { color: C.dark } });
  s.addText("每个状态变化都触发必要的通知或数据更新", { x: 9.55, y: 6.33, w: 2.6, h: 0.13, fontFace: font, fontSize: 8.8, color: C.white, align: "center", margin: 0 });
}

function slide08() {
  const s = pptx.addSlide();
  addBg(s);
  addHeader(s, "学生端功能完成情况", "07 STUDENT SIDE", 8);
  const features = [
    ["商品浏览", "列表、分类、搜索、详情、多图、相似推荐"],
    ["交易操作", "购物车、收藏、立即购买、付款、发货、确认收货"],
    ["沟通评价", "私信会话、未读消息、完成订单后评价"],
    ["个人中心", "资料编辑、头像、密码、交易统计、最近浏览、通知"],
    ["治理入口", "商品详情页举报，后台处理后收到通知"],
    ["发布管理", "发布、编辑、下架、删除，配合审核状态"],
  ];
  features.forEach((f, i) => {
    const x = 0.75 + (i % 3) * 4.18;
    const y = 1.5 + Math.floor(i / 3) * 2.06;
    const color = [C.green, C.gold, C.blue, C.coral, C.green, C.gold][i];
    s.addShape(S.RECTANGLE, { x, y, w: 3.55, h: 1.48, fill: { color: C.white }, line: { color: C.line }, shadow: shadow() });
    s.addShape(S.OVAL, { x: x + 0.25, y: y + 0.36, w: 0.56, h: 0.56, fill: { color }, line: { color } });
    s.addText(String(i + 1), { x: x + 0.25, y: y + 0.49, w: 0.56, h: 0.12, fontFace: "Arial Black", fontSize: 8, color: C.white, align: "center", margin: 0 });
    s.addText(f[0], { x: x + 1.0, y: y + 0.28, w: 2.05, h: 0.26, fontFace: font, fontSize: 13.5, bold: true, color: C.ink, margin: 0 });
    s.addText(f[1], { x: x + 1.0, y: y + 0.72, w: 2.18, h: 0.34, fontFace: font, fontSize: 8.7, color: C.muted, fit: "shrink", margin: 0 });
  });
}

function slide09() {
  const s = pptx.addSlide();
  addBg(s, C.white);
  addHeader(s, "管理员后台与平台治理", "08 ADMIN", 9);
  s.addShape(S.RECTANGLE, { x: 0.76, y: 1.46, w: 4.05, h: 4.46, fill: { color: C.dark }, line: { color: C.dark }, shadow: shadow() });
  s.addText("后台首页", { x: 1.1, y: 1.92, w: 2.2, h: 0.35, fontFace: font, fontSize: 22, color: C.white, bold: true, margin: 0 });
  s.addText("用户数、商品数、订单数、成交额、待审核、待处理举报集中展示。", {
    x: 1.12,
    y: 2.62,
    w: 3.15,
    h: 0.68,
    fontFace: font,
    fontSize: 13,
    color: "DDEFE6",
    fit: "shrink",
    margin: 0,
  });
  addStat(s, 1.12, 4.35, 1.35, "审", "商品审核", C.green);
  addStat(s, 2.72, 4.35, 1.35, "管", "用户治理", C.gold);
  const ops = [
    ["商品审核", "通过后进入在售，拒绝后下架并通知发布者。", C.green],
    ["用户管理", "查看用户列表，支持冻结和启用账号。", C.gold],
    ["订单查看", "按交易状态查看买卖双方和金额。", C.blue],
    ["举报处理", "处理或驳回举报，记录处理备注并通知举报人。", C.coral],
  ];
  ops.forEach((op, i) => addCard(s, 5.3 + (i % 2) * 3.52, 1.55 + Math.floor(i / 2) * 2.05, 3.08, 1.5, op[0], op[1], { accent: op[2], bodySize: 9.2 }));
}

function slide10() {
  const s = pptx.addSlide();
  addBg(s);
  addHeader(s, "接口开发与联调验证", "09 API & TEST", 10);
  const bars = [
    ["认证/用户", 100, C.green],
    ["商品/购物车/收藏", 100, C.gold],
    ["订单/评价/消息", 100, C.blue],
    ["后台/举报/通知", 100, C.coral],
  ];
  bars.forEach((b, i) => {
    const y = 1.75 + i * 0.78;
    s.addText(b[0], { x: 0.82, y: y + 0.08, w: 2.1, h: 0.2, fontFace: font, fontSize: 11, bold: true, color: C.ink, margin: 0 });
    s.addShape(S.RECTANGLE, { x: 3.05, y: y + 0.06, w: 7.3, h: 0.28, fill: { color: C.white }, line: { color: C.line } });
    s.addShape(S.RECTANGLE, { x: 3.05, y: y + 0.06, w: 7.3 * (b[1] / 100), h: 0.28, fill: { color: b[2] }, line: { color: b[2] } });
    s.addText("已完成", { x: 10.63, y: y + 0.05, w: 1.0, h: 0.2, fontFace: font, fontSize: 9.2, color: b[2], bold: true, margin: 0 });
  });
  addCard(s, 0.82, 5.02, 3.55, 1.05, "后端验证", "mvn test 通过，Spring Boot 分层编译和上下文测试正常。", { accent: C.green, bodySize: 9 });
  addCard(s, 4.87, 5.02, 3.55, 1.05, "前端验证", "npm run build 通过，Vue 组件和 Vite 构建流程正常。", { accent: C.blue, bodySize: 9 });
  addCard(s, 8.92, 5.02, 3.55, 1.05, "联调验证", "登录、浏览、下单、评价、举报、后台处理主链路通过。", { accent: C.coral, bodySize: 9 });
}

function slide11() {
  const s = pptx.addSlide();
  addBg(s, C.white);
  addHeader(s, "演示路径与默认账号", "10 DEMO", 11);
  s.addText("建议答辩演示顺序", { x: 0.82, y: 1.5, w: 2.2, h: 0.3, fontFace: font, fontSize: 16, bold: true, color: C.ink, margin: 0 });
  addProcess(s, ["用户登录", "浏览商品", "创建订单", "确认收货", "发表评价"], 2.05, [C.green, C.gold, C.blue, C.coral, C.green]);
  addProcess(s, ["发布商品", "后台审核", "商品上架", "用户举报", "后台处理"], 3.62, [C.green, C.blue, C.gold, C.coral, C.dark]);
  addMiniTable(s, 0.9, 5.45, [
    ["类型", "账号", "密码", "用途"],
    ["普通用户", "20260001", "123456", "买家演示"],
    ["普通用户", "20260002", "123456", "卖家演示"],
    ["管理员", "admin", "123456", "后台审核与治理"],
  ], [1.65, 2.3, 1.9, 3.5]);
  s.addShape(S.RECTANGLE, { x: 10.2, y: 5.45, w: 2.25, h: 1.35, fill: { color: C.mint }, line: { color: C.mint } });
  s.addText("访问入口", { x: 10.45, y: 5.72, w: 1.75, h: 0.22, fontFace: font, fontSize: 12, color: C.dark, bold: true, align: "center", margin: 0 });
  s.addText("http://localhost:5173", { x: 10.35, y: 6.15, w: 1.95, h: 0.22, fontFace: "Consolas", fontSize: 9.3, color: C.green, align: "center", margin: 0 });
}

function slide12() {
  const s = pptx.addSlide();
  addBg(s, C.dark);
  s.addShape(S.RECTANGLE, { x: 0, y: 0, w: W, h: H, fill: { color: C.dark }, line: { color: C.dark } });
  s.addShape(S.RECTANGLE, { x: 0, y: 0, w: 0.38, h: H, fill: { color: C.gold }, line: { color: C.gold } });
  s.addText("总结与展望", {
    x: 0.95,
    y: 0.95,
    w: 4.2,
    h: 0.55,
    fontFace: font,
    fontSize: 34,
    bold: true,
    color: C.white,
    margin: 0,
  });
  s.addText("本项目完成了校园二手交易平台从需求、原型、架构、开发、联调、测试到答辩材料的完整交付。", {
    x: 0.98,
    y: 1.85,
    w: 6.4,
    h: 0.74,
    fontFace: font,
    fontSize: 17,
    bold: true,
    color: "DDEFE6",
    fit: "shrink",
    margin: 0,
  });
  const cards = [
    ["已完成", "前后端分离、交易闭环、后台治理、文档交付"],
    ["代码特点", "分层清晰、状态集中、接口封装、功能不过度复杂"],
    ["后续扩展", "支付沙箱、信用评分、消息推送、移动端适配"],
  ];
  cards.forEach((c, i) => {
    s.addShape(S.RECTANGLE, { x: 0.98 + i * 4.08, y: 4.35, w: 3.45, h: 1.15, fill: { color: i === 1 ? C.mint : C.white }, line: { color: i === 1 ? C.mint : C.white }, shadow: shadow() });
    s.addText(c[0], { x: 1.22 + i * 4.08, y: 4.62, w: 0.95, h: 0.24, fontFace: font, fontSize: 13, bold: true, color: C.green, margin: 0 });
    s.addText(c[1], { x: 2.12 + i * 4.08, y: 4.58, w: 1.95, h: 0.36, fontFace: font, fontSize: 9.3, color: C.ink, fit: "shrink", margin: 0 });
  });
  s.addText("谢谢", { x: 9.05, y: 1.22, w: 2.5, h: 0.82, fontFace: "Arial Black", fontSize: 44, color: C.gold, bold: true, align: "center", margin: 0 });
  s.addText("Q & A", { x: 9.35, y: 2.18, w: 1.9, h: 0.4, fontFace: "Arial Black", fontSize: 22, color: C.white, align: "center", margin: 0 });
}

const slideBuilders = [
  slide01,
  slide02,
  slide03,
  slide04,
  slide05,
  slide06,
  slide07,
  slide08,
  slide09,
  slide10,
  slide11,
  slide12,
];

const limit = Number(process.argv[2] || 0);
(limit > 0 ? slideBuilders.slice(0, limit) : slideBuilders).forEach((fn) => fn());

const suffix = limit > 0 ? `-check-${limit}` : "";
const out = path.join(__dirname, `校园二手交易平台-答辩PPT${suffix}.pptx`);
pptx.writeFile({ fileName: out }).then(() => {
  console.log(out);
});
