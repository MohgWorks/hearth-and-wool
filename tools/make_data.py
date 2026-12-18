"""Writes the Hearth & Wool JSON assets and data (models, item definitions, equipment,
recipes, tags, advancements, lang). Usage: python3 tools/make_data.py <common/src/main/resources>"""
import json
import os
import sys

NS = 'hearthandwool'
WOOL_RED = -2339768  # 0xFFDC4C48
DRINKS = ['mug_of_hot_water', 'hot_cocoa', 'spiced_cider', 'pine_needle_tea', 'honey_milk']
PLAIN = ['mug', 'mug_of_water', 'fur_boots', 'fur_lining'] + DRINKS
DYEABLE = ['knit_beanie', 'wool_sweater', 'wool_trousers', 'wool_scarf']
COZY = ['knit_beanie', 'wool_sweater', 'wool_trousers', 'fur_boots', 'wool_scarf']


def write(root, path, data):
    full = os.path.join(root, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, 'w') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


def ns(x):
    return f'{NS}:{x}'


def main(root):
    a = f'assets/{NS}'
    d = f'data/{NS}'
    # ---- item models + definitions
    for name in PLAIN:
        write(root, f'{a}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': ns('item/' + name)}})
        write(root, f'{a}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': ns('item/' + name)}})
    for name in DYEABLE:
        write(root, f'{a}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {
            'layer0': ns('item/' + name), 'layer1': ns('item/' + name + '_overlay')}})
        write(root, f'{a}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': ns('item/' + name),
                                                         'tints': [{'type': 'minecraft:dye', 'default': WOOL_RED}]}})
    # ---- equipment assets (worn layers)
    dyed = {'dyeable': {'color_when_undyed': WOOL_RED}}
    write(root, f'{a}/equipment/wool.json', {'layers': {
        'humanoid': [dict(dyed, texture=ns('wool')), {'texture': ns('wool_overlay')}],
        'humanoid_leggings': [dict(dyed, texture=ns('wool'))]}})
    write(root, f'{a}/equipment/fur.json', {'layers': {'humanoid': [{'texture': ns('fur')}]}})
    write(root, f'{a}/equipment/wool_scarf.json', {'layers': {'humanoid': [dict(dyed, texture=ns('wool_scarf'))]}})

    # ---- tags
    write(root, 'data/minecraft/tags/item/freeze_immune_wearables.json', {'values': [ns(x) for x in COZY]})
    write(root, f'{d}/tags/item/warm_drinks.json', {'values': [ns(x) for x in DRINKS]})
    write(root, f'{d}/tags/item/cozy_clothing.json', {'values': [ns(x) for x in COZY]})
    write(root, f'{d}/tags/item/repairs_wool_armor.json', {'values': ['#minecraft:wool']})
    write(root, f'{d}/tags/item/repairs_fur_armor.json', {'values': ['minecraft:rabbit_hide', 'minecraft:leather']})
    write(root, 'data/minecraft/tags/item/head_armor.json', {'values': [ns('knit_beanie')]})
    write(root, 'data/minecraft/tags/item/chest_armor.json', {'values': [ns('wool_sweater')]})
    write(root, 'data/minecraft/tags/item/leg_armor.json', {'values': [ns('wool_trousers')]})
    write(root, 'data/minecraft/tags/item/foot_armor.json', {'values': [ns('fur_boots')]})

    # ---- recipes
    r = f'{d}/recipe'
    write(root, f'{r}/mug.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc',
                                  'key': {'#': 'minecraft:brick'}, 'pattern': ['# #', ' # '],
                                  'result': {'count': 2, 'id': ns('mug')}})
    for kind, time in [('smelting', 200), ('smoking', 100), ('campfire_cooking', 600)]:
        write(root, f'{r}/mug_of_hot_water_from_{kind}.json', {'type': 'minecraft:' + kind, 'category': 'food',
                                                                'cookingtime': time, 'experience': 0.1,
                                                                'ingredient': ns('mug_of_water'),
                                                                'result': {'id': ns('mug_of_hot_water')}})

    def shapeless(name, ingredients, group='warm_drinks'):
        write(root, f'{r}/{name}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': group,
                                         'ingredients': ingredients, 'result': {'id': ns(name)}})

    hw = ns('mug_of_hot_water')
    shapeless('hot_cocoa', [hw, 'minecraft:cocoa_beans', 'minecraft:sugar', 'minecraft:milk_bucket'])
    shapeless('spiced_cider', [hw, 'minecraft:apple', 'minecraft:sweet_berries'])
    shapeless('pine_needle_tea', [hw, 'minecraft:spruce_leaves', 'minecraft:spruce_leaves'])
    shapeless('honey_milk', [hw, 'minecraft:honey_bottle', 'minecraft:milk_bucket'])

    def shaped(name, pattern, key, group=None):
        data = {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'key': key, 'pattern': pattern,
                'result': {'id': ns(name)}}
        if group:
            data['group'] = group
        write(root, f'{r}/{name}.json', data)

    wool = {'X': '#minecraft:wool'}
    shaped('knit_beanie', ['XXX', 'X X'], wool)
    shaped('wool_sweater', ['X X', 'XXX', 'XXX'], wool)
    shaped('wool_trousers', ['XXX', 'X X', 'X X'], wool)
    shaped('fur_boots', ['W W', 'R R', 'L L'], {'W': '#minecraft:wool', 'R': 'minecraft:rabbit_hide', 'L': 'minecraft:leather'})
    shaped('wool_scarf', ['S S', 'XXX'], {'X': '#minecraft:wool', 'S': 'minecraft:string'})
    write(root, f'{r}/fur_lining.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': 'fur_lining',
                                         'ingredients': ['minecraft:rabbit_hide', 'minecraft:rabbit_hide', '#minecraft:wool'],
                                         'result': {'id': ns('fur_lining')}})
    write(root, f'{r}/fur_lining_from_leather.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': 'fur_lining',
                                                      'ingredients': ['minecraft:leather', '#minecraft:wool'],
                                                      'result': {'id': ns('fur_lining')}})
    write(root, f'{r}/fur_lined_armor.json', {'type': ns('fur_lining'), 'lining': ns('fur_lining')})
    for name in DYEABLE:
        write(root, f'{r}/{name}_dyed.json', {'type': 'minecraft:crafting_dye', 'dye': '#minecraft:dyes', 'group': 'dyed_wool_clothing',
                                              'result': {'id': ns(name)}, 'target': ns(name)})

    # ---- advancements
    def adv(name, parent, icon, criteria, frame='task'):
        write(root, f'{d}/advancement/{name}.json', {
            'parent': parent, 'criteria': criteria, 'requirements': [list(criteria)],
            'display': {'icon': {'id': icon}, 'frame': frame,
                        'title': {'translate': f'advancements.{NS}.{name}.title'},
                        'description': {'translate': f'advancements.{NS}.{name}.description'}}})

    def player(pred):
        return {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': pred}

    adv('toasty', 'minecraft:husbandry/root', ns('hot_cocoa'), {'toasty': {'trigger': 'minecraft:consume_item', 'conditions': {
        'item': {'items': '#' + ns('warm_drinks')}, 'player': player({'minecraft:effects': {'minecraft:freezing': {}}})}}})
    adv('dressed_for_the_weather', ns('toasty'), ns('wool_sweater'), {'dressed': {'trigger': 'minecraft:tick', 'conditions': {
        'player': player({'minecraft:equipment': {'head': {'items': ns('knit_beanie')}, 'chest': {'items': ns('wool_sweater')},
                                                  'legs': {'items': ns('wool_trousers')}, 'feet': {'items': ns('fur_boots')}}})}}})
    adv('lined_up', ns('toasty'), ns('fur_lining'), {'lined_up': {'trigger': 'minecraft:inventory_changed', 'conditions': {
        'items': [{'items': 'minecraft:netherite_chestplate', 'components': {ns('fur_lined'): {}}}]}}}, frame='goal')

    # ---- lang
    names = {
        'mug': 'Mug', 'mug_of_water': 'Mug of Water', 'mug_of_hot_water': 'Mug of Hot Water', 'hot_cocoa': 'Hot Cocoa',
        'spiced_cider': 'Spiced Cider', 'pine_needle_tea': 'Pine Needle Tea', 'honey_milk': 'Honey Milk',
        'knit_beanie': 'Knit Beanie', 'wool_sweater': 'Wool Sweater', 'wool_trousers': 'Wool Trousers',
        'fur_boots': 'Fur Boots', 'wool_scarf': 'Wool Scarf', 'fur_lining': 'Fur Lining'}
    lang = {f'item.{NS}.{k}': v for k, v in names.items()}
    lang.update({
        f'item.{NS}.fur_lined.tooltip': 'Fur-Lined',
        f'effect.{NS}.warmth': 'Warmth',
        'itemGroup.hearthandwool': 'Hearth & Wool',
        f'advancements.{NS}.toasty.title': 'Toasty',
        f'advancements.{NS}.toasty.description': 'Drink something warm while Freezing',
        f'advancements.{NS}.dressed_for_the_weather.title': 'Dressed for the Weather',
        f'advancements.{NS}.dressed_for_the_weather.description': 'Wear a Knit Beanie, Wool Sweater, Wool Trousers and Fur Boots',
        f'advancements.{NS}.lined_up.title': 'Lined Up',
        f'advancements.{NS}.lined_up.description': 'Fur-line a Netherite Chestplate',
    })
    write(root, f'{a}/lang/en_us.json', lang)


if __name__ == '__main__':
    main(sys.argv[1])
