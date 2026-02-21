export const deviceConfig = {
  phone: {
    iphone: [
      { key: 'iphone-16-pro', name: 'iPhone 16 Pro', specs: { '处理器': 'A18 Pro', '屏幕': '6.3英寸 OLED', '内存': '8GB', '存储': '128GB起', '相机': '4800万像素' } },
      { key: 'iphone-15-pro', name: 'iPhone 15 Pro', specs: { '处理器': 'A17 Pro', '屏幕': '6.1英寸 OLED', '内存': '8GB', '存储': '128GB起', '相机': '4800万像素' } },
      { key: 'iphone-14', name: 'iPhone 14', specs: { '处理器': 'A15 Bionic', '屏幕': '6.1英寸 OLED', '内存': '6GB', '存储': '128GB起', '相机': '1200万像素' } },
    ],
    xiaomi: [
      { key: 'xiaomi-15', name: '小米15', specs: { '处理器': '骁龙8 Gen4', '屏幕': '6.36英寸 OLED', '内存': '12GB起', '存储': '256GB起', '相机': '5000万像素' } },
      { key: 'xiaomi-14-pro', name: '小米14 Pro', specs: { '处理器': '骁龙8 Gen3', '屏幕': '6.73英寸 OLED', '内存': '12GB起', '存储': '256GB起', '相机': '5000万像素' } },
    ],
    huawei: [
      { key: 'mate-60-pro', name: 'Mate 60 Pro', specs: { '处理器': '麒麟9000S', '屏幕': '6.82英寸 OLED', '内存': '12GB', '存储': '256GB起', '相机': '5000万像素' } },
      { key: 'p60-pro', name: 'P60 Pro', specs: { '处理器': '骁龙8+ Gen1', '屏幕': '6.67英寸 OLED', '内存': '8GB起', '存储': '256GB起', '相机': '4800万像素' } },
    ],
    samsung: [
      { key: 'galaxy-s24-ultra', name: 'Galaxy S24 Ultra', specs: { '处理器': '骁龙8 Gen3', '屏幕': '6.8英寸 AMOLED', '内存': '12GB', '存储': '256GB起', '相机': '2亿像素' } },
      { key: 'galaxy-s24', name: 'Galaxy S24', specs: { '处理器': '骁龙8 Gen3', '屏幕': '6.2英寸 AMOLED', '内存': '8GB', '存储': '128GB起', '相机': '5000万像素' } },
    ],
    oppo: [
      { key: 'find-x7-pro', name: 'Find X7 Pro', specs: { '处理器': '天玑9300', '屏幕': '6.82英寸 OLED', '内存': '12GB起', '存储': '256GB起', '相机': '5000万像素' } },
      { key: 'reno-11-pro', name: 'Reno11 Pro', specs: { '处理器': '天玑8200', '屏幕': '6.7英寸 OLED', '内存': '12GB', '存储': '256GB起', '相机': '5000万像素' } },
    ],
    vivo: [
      { key: 'x100-pro', name: 'X100 Pro', specs: { '处理器': '天玑9300', '屏幕': '6.78英寸 OLED', '内存': '12GB起', '存储': '256GB起', '相机': '5000万像素' } },
      { key: 'iqoo-12', name: 'iQOO 12', specs: { '处理器': '骁龙8 Gen3', '屏幕': '6.78英寸 AMOLED', '内存': '12GB起', '存储': '256GB起', '相机': '5000万像素' } },
    ],
  },
  laptop: {
    macbook: [
      { key: 'macbook-pro-14-m3', name: 'MacBook Pro 14" M3', specs: { '处理器': 'Apple M3 Pro', '屏幕': '14.2英寸 Liquid Retina XDR', '内存': '18GB起', '存储': '512GB起', '电池': '70Wh' } },
      { key: 'macbook-air-m2', name: 'MacBook Air M2', specs: { '处理器': 'Apple M2', '屏幕': '13.6英寸 Liquid Retina', '内存': '8GB起', '存储': '256GB起', '电池': '52.6Wh' } },
    ],
    lenovo: [
      { key: 'thinkpad-x1-carbon', name: 'ThinkPad X1 Carbon', specs: { '处理器': 'Intel Core Ultra 7', '屏幕': '14英寸 IPS', '内存': '16GB起', '存储': '512GB起', '重量': '1.12kg' } },
      { key: 'yoga-9i', name: 'Yoga 9i', specs: { '处理器': 'Intel Core Ultra 7', '屏幕': '14英寸 OLED', '内存': '16GB', '存储': '512GB起', '重量': '1.39kg' } },
    ],
    dell: [
      { key: 'xps-15', name: 'XPS 15', specs: { '处理器': 'Intel Core i7-13700H', '屏幕': '15.6英寸 OLED', '内存': '16GB起', '存储': '512GB起', '显卡': 'RTX 4060' } },
      { key: 'inspiron-15', name: 'Inspiron 15', specs: { '处理器': 'Intel Core i5-1335U', '屏幕': '15.6英寸 FHD', '内存': '8GB起', '存储': '512GB起', '显卡': '集成显卡' } },
    ],
    asus: [
      { key: 'rog-zephyrus-g14', name: 'ROG Zephyrus G14', specs: { '处理器': 'AMD Ryzen 9 7940HS', '屏幕': '14英寸 QHD', '内存': '16GB', '存储': '1TB', '显卡': 'RTX 4060' } },
      { key: 'zenbook-14', name: 'ZenBook 14', specs: { '处理器': 'Intel Core Ultra 5', '屏幕': '14英寸 OLED', '内存': '16GB', '存储': '512GB', '重量': '1.2kg' } },
    ],
    hp: [
      { key: 'spectre-x360', name: 'Spectre x360', specs: { '处理器': 'Intel Core Ultra 7', '屏幕': '14英寸 OLED', '内存': '16GB', '存储': '1TB', '重量': '1.41kg' } },
      { key: 'envy-15', name: 'Envy 15', specs: { '处理器': 'Intel Core i7-13700H', '屏幕': '15.6英寸 OLED', '内存': '16GB', '存储': '512GB', '显卡': 'RTX 4060' } },
    ],
    surface: [
      { key: 'surface-pro-9', name: 'Surface Pro 9', specs: { '处理器': 'Intel Core i5/i7', '屏幕': '13英寸 PixelSense', '内存': '8GB起', '存储': '128GB起', '重量': '879g' } },
      { key: 'surface-laptop-5', name: 'Surface Laptop 5', specs: { '处理器': 'Intel Core i5/i7', '屏幕': '13.5英寸 PixelSense', '内存': '8GB起', '存储': '256GB起', '重量': '1.27kg' } },
    ],
  },
  camera: {
    canon: [
      { key: 'eos-r5', name: 'EOS R5', specs: { '传感器': '全画幅 4500万像素', '对焦': '1053点相位检测', '视频': '8K RAW', '防抖': '8级机身防抖', '重量': '738g' } },
      { key: 'eos-r50', name: 'EOS R50', specs: { '传感器': 'APS-C 2420万像素', '对焦': '651点相位检测', '视频': '4K 30fps', '防抖': '数字防抖', '重量': '375g' } },
    ],
    nikon: [
      { key: 'z8', name: 'Z8', specs: { '传感器': '全画幅 4571万像素', '对焦': '493点相位检测', '视频': '8K 60fps', '防抖': '6级机身防抖', '重量': '820g' } },
      { key: 'z50', name: 'Z50', specs: { '传感器': 'APS-C 2088万像素', '对焦': '209点相位检测', '视频': '4K 30fps', '防抖': '无机身防抖', '重量': '395g' } },
    ],
    sony: [
      { key: 'a7r-v', name: 'α7R V', specs: { '传感器': '全画幅 6100万像素', '对焦': '693点相位检测', '视频': '4K 60fps', '防抖': '8级机身防抖', '重量': '723g' } },
      { key: 'a6700', name: 'α6700', specs: { '传感器': 'APS-C 2600万像素', '对焦': '759点相位检测', '视频': '4K 120fps', '防抖': '5级机身防抖', '重量': '493g' } },
    ],
    fuji: [
      { key: 'x-t5', name: 'X-T5', specs: { '传感器': 'APS-C 4020万像素', '对焦': '425点相位检测', '视频': '6.2K 30fps', '防抖': '7级机身防抖', '重量': '557g' } },
      { key: 'x100vi', name: 'X100VI', specs: { '传感器': 'APS-C 4020万像素', '对焦': '425点相位检测', '视频': '6.2K 30fps', '防抖': '6级机身防抖', '重量': '521g' } },
    ],
    panasonic: [
      { key: 'lumix-s5ii', name: 'LUMIX S5II', specs: { '传感器': '全画幅 2420万像素', '对焦': '779点相位检测', '视频': '6K 30fps', '防抖': '5级机身防抖', '重量': '740g' } },
      { key: 'lumix-g9ii', name: 'LUMIX G9II', specs: { '传感器': 'M4/3 2521万像素', '对焦': '779点相位检测', '视频': '5.7K 60fps', '防抖': '8级机身防抖', '重量': '658g' } },
    ],
  },
  smart: {
    'apple-watch': [
      { key: 'apple-watch-series-9', name: 'Apple Watch Series 9', specs: { '处理器': 'S9 SiP', '屏幕': '45mm Always-On', '续航': '18小时', '防水': '50米', '健康': '血氧+心率' } },
      { key: 'apple-watch-ultra-2', name: 'Apple Watch Ultra 2', specs: { '处理器': 'S9 SiP', '屏幕': '49mm Always-On', '续航': '60小时', '防水': '100米', '健康': '血氧+心率+体温' } },
    ],
    'mi-band': [
      { key: 'mi-band-8', name: '小米手环8', specs: { '屏幕': '1.62英寸 AMOLED', '续航': '16天', '防水': '5ATM', '健康': '血氧+心率+睡眠', '重量': '25g' } },
      { key: 'mi-band-8-pro', name: '小米手环8 Pro', specs: { '屏幕': '1.74英寸 AMOLED', '续航': '14天', '防水': '5ATM', '健康': '血氧+心率+睡眠', '重量': '35g' } },
    ],
    'huawei-watch': [
      { key: 'watch-gt4', name: 'WATCH GT 4', specs: { '屏幕': '1.43英寸 AMOLED', '续航': '14天', '防水': '5ATM', '健康': '血氧+心率+体温', '重量': '48g' } },
      { key: 'watch-4-pro', name: 'WATCH 4 Pro', specs: { '屏幕': '1.5英寸 AMOLED', '续航': '21天', '防水': '5ATM', '健康': '血氧+心率+体温+ECG', '重量': '56g' } },
    ],
    fitbit: [
      { key: 'charge-6', name: 'Charge 6', specs: { '屏幕': '1.04英寸 AMOLED', '续航': '7天', '防水': '50米', '健康': '血氧+心率+ECG', '重量': '22g' } },
      { key: 'sense-2', name: 'Sense 2', specs: { '屏幕': '1.58英寸 AMOLED', '续航': '6天', '防水': '50米', '健康': '血氧+心率+ECG+皮肤温度', '重量': '40g' } },
    ],
    garmin: [
      { key: 'fenix-7', name: 'Fenix 7', specs: { '屏幕': '1.3英寸 MIP', '续航': '18天', '防水': '100米', '健康': '血氧+心率+睡眠', '重量': '79g' } },
      { key: 'forerunner-965', name: 'Forerunner 965', specs: { '屏幕': '1.4英寸 AMOLED', '续航': '31天', '防水': '50米', '健康': '血氧+心率+睡眠', '重量': '53g' } },
    ],
  },
}
