
// Resolves product image filenames to category folders in /public.

const IMAGE_FOLDER_BY_FILENAME = {
    "brown-bread.jpg": "BAKERY",
    "chocolate-cake.jpg": "BAKERY",
    "cupcake.jpg": "BAKERY",
    "egg-puff.jpg": "BAKERY",
    "milk-bread.jpg": "BAKERY",
    "veg-puff.jpg": "BAKERY",

    "brownie.jpg": "CAFE",
    "cappuccino.jpg": "CAFE",
    "cold-coffee.jpg": "CAFE",
    "filter-coffee.jpg": "CAFE",
    "masala-chai.jpg": "CAFE",
    "veg-sandwich.jpg": "CAFE",

    "blue-jeans.jpg": "CLOTHING",
    "cotton-kurta.jpg": "CLOTHING",
    "cotton-t-shirt.jpg": "CLOTHING",
    "dupatta.jpg": "CLOTHING",
    "formal-shirt.jpg": "CLOTHING",
    "silk-saree.jpg": "CLOTHING",

    "earphones.jpg": "ELECTRONICS",
    "extension-board.jpg": "ELECTRONICS",
    "led-bulb.jpg": "ELECTRONICS",
    "phone-charger.jpg": "ELECTRONICS",
    "power-bank.jpg": "ELECTRONICS",
    "usb-cable.jpg": "ELECTRONICS",

    "chocolate-gift-hamper.jpg": "FLOWER SHOP",
    "flower-and-cake-hamper.jpg": "FLOWER SHOP",
    "jasmine-garland.jpg": "FLOWER SHOP",
    "lily-bouquet.jpg": "FLOWER SHOP",
    "orchid-arrangement.jpg": "FLOWER SHOP",
    "rose-bouquet.jpg": "FLOWER SHOP",

    "glucose-biscuits.jpg": "GROCERY",
    "potato-chips.jpg": "GROCERY",
    "roasted-peanuts.jpg": "GROCERY",
    "sona-masoori-rice-5kg.jpg": "GROCERY",
    "sunflower-oil-1l.jpg": "GROCERY",
    "toor-dal-1kg.jpg": "GROCERY",

    "cold-pressed-groundnut-oil-1l.jpg": "ORGANIC STORE",
    "forest-honey-500g.jpg": "ORGANIC STORE",
    "foxtail-millet-1kg.jpg": "ORGANIC STORE",
    "jaggery-1kg.jpg": "ORGANIC STORE",
    "organic-turmeric-200g.jpg": "ORGANIC STORE",
    "ragi-millet-1kg.jpg": "ORGANIC STORE",

    "antiseptic-liquid.jpg": "PHARMACY",
    "bandage-roll.jpg": "PHARMACY",
    "bp-monitor.jpg": "PHARMACY",
    "digital-thermometer.jpg": "PHARMACY",
    "face-masks-pack.jpg": "PHARMACY",
    "hand-sanitiser.jpg": "PHARMACY",

    "ball-pen-pack.jpg": "STATIONERY",
    "colour-pencils.jpg": "STATIONERY",
    "file-folder.jpg": "STATIONERY",
    "notebook.jpg": "STATIONERY",
    "sketch-book.jpg": "STATIONERY",
    "stapler.jpg": "STATIONERY",
};

export function getProductImageUrl(imagePath) {
    if (!imagePath) return "/vite.svg";

    if (/^https?:\/\//i.test(imagePath)) {
        return imagePath;
    }

    const filename = String(imagePath).split(/[\\/]/).pop();
    const folder = IMAGE_FOLDER_BY_FILENAME[filename];

    if (folder) {
        return `/product_images_all_categories/${encodeURIComponent(folder)}/${encodeURIComponent(filename)}`;
    }

    return imagePath.startsWith("/") ? imagePath : `/${imagePath}`;
}
