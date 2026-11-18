#!/usr/bin/perl
use strict;
use warnings;
use File::Basename;
use File::Spec;

if (@ARGV < 1) {
    die "Usage: $0 <new_block_texture_file_name> [new_block_name]\nExample: $0 stone_arch.png STONE_ARCH\n";
}

my $texture_file = $ARGV[0];
my $texture_name = basename($texture_file);
$texture_name =~ s/\.png$//;

my $new_block_name = $ARGV[1] || uc($texture_name);
my $new_block_id = lc($new_block_name);

my $texture_path = "src/main/resources/assets/paulsmod/textures/block/$texture_file";
if (!-e $texture_path) {
    die "Error: Texture file '$texture_path' does not exist.\n";
}

print "Cloning LATTICE_ARCH to $new_block_name (ID: $new_block_id) with texture $texture_name\n";

# 1. ModBlocks.java
update_java_file(
    "src/main/java/net/lapointep/paulsmod/block/ModBlocks.java",
    qr/(public static final Block LATTICE_ARCH = registerBlock\("lattice_arch",.*?\);)/,
    "public static final Block $new_block_name = registerBlock(\"$new_block_id\",properties -> new CommonBlock(properties.strength(2f).noOcclusion().sound(SoundType.WOOD)));"
);

# 2. ModRecipeProvider.java
# The LATTICE_ARCH recipe is a 'shaped' recipe.
my $recipe_search = qr/(shaped\(RecipeCategory\.MISC, ModBlocks\.LATTICE_ARCH\)\s*\.pattern\("RRR"\)\s*\.pattern\("RR "\)\s*\.pattern\("R  "\)\s*\.define\('R', Items\.STICK\)\s*\.unlockedBy\(getHasName\(Items\.STICK\), has\(Items\.STICK\)\)\s*\.group\("blocks"\)\s*\.save\(output\);)/s;
my $recipe_replace = <<EOF;
                shaped(RecipeCategory.MISC, ModBlocks.$new_block_name)
                        .pattern("RRR")
                        .pattern("RR ")
                        .pattern("R  ")
                        .define('R', Items.STICK)
                        .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                        .group("blocks")
                        .save(output);
EOF
update_java_file("src/main/java/net/lapointep/paulsmod/datagen/ModRecipeProvider.java", $recipe_search, $recipe_replace);

# 3. ModBlockLootTableProvider.java
update_java_file(
    "src/main/java/net/lapointep/paulsmod/datagen/ModBlockLootTableProvider.java",
    qr/(dropSelf\(ModBlocks\.LATTICE_ARCH\);)/,
    "dropSelf(ModBlocks.$new_block_name);"
);

# 4. ModCreativeModeTabs.java
update_java_file(
    "src/main/java/net/lapointep/paulsmod/creativemodetab/ModCreativeModeTabs.java",
    qr/(output\.accept\(ModBlocks\.LATTICE_ARCH\);)/,
    "output.accept(ModBlocks.$new_block_name);"
);

# 5. Create JSON files
create_json_files($new_block_id, $texture_name);

print "Successfully updated files and created JSONs for $new_block_name.\n";

sub update_java_file {
    my ($file, $search, $replace_line) = @_;
    print "Updating $file...\n";
    
    open(my $fh, '<', $file) or die "Could not open $file: $!";
    my $content = do { local $/; <$fh> };
    close($fh);

    if ($content =~ /(([ \t]*)$search)/) {
        my $full_match = $1;
        my $indent = $2;
        # Check if already exists to avoid duplicates
        if ($content =~ /\Q$replace_line\E/) {
            print "  Skip: $file already contains the new entry.\n";
            return;
        }
        $content =~ s/(\Q$full_match\E)/$1\n$indent$replace_line/;
        
        open(my $out, '>', $file) or die "Could not open $file for writing: $!";
        print $out $content;
        close($out);
        print "  Updated $file.\n";
    } else {
        warn "  Warning: Could not find target pattern in $file.\n";
    }
}

sub create_json_files {
    my ($id, $texture) = @_;
    
    # Blockstate
    my $bs_path = "src/main/resources/assets/paulsmod/blockstates/$id.json";
    my $bs_content = <<EOF;
{
  "variants": {
    "facing=north": {
      "model": "paulsmod:block/$id"
    },
    "facing=south": {
      "model": "paulsmod:block/$id",
      "y": 180
    },
    "facing=west": {
      "model": "paulsmod:block/$id",
      "y": 270
    },
    "facing=east": {
      "model": "paulsmod:block/$id",
      "y": 90
    }
  }
}
EOF
    write_file($bs_path, $bs_content);

    # Block model
    my $bm_path = "src/main/resources/assets/paulsmod/models/block/$id.json";
    # Read template from lattice_arch.json and replace textures
    open(my $fh, '<', "src/main/resources/assets/paulsmod/models/block/lattice_arch.json") or die $!;
    my $bm_content = do { local $/; <$fh> };
    close($fh);
    
    $bm_content =~ s/paulsmod:block\/lattice_arch/paulsmod:block\/$texture/g;
    write_file($bm_path, $bm_content);

    # Item JSON (New version of item models)
    my $item_path = "src/main/resources/assets/paulsmod/items/$id.json";
    my $item_content = <<EOF;
{
  "model": {
    "type": "minecraft:model",
    "model": "paulsmod:block/$id"
  }
}
EOF
    write_file($item_path, $item_content);
}

sub write_file {
    my ($path, $content) = @_;
    if (-e $path) {
        print "  Skip: $path already exists.\n";
        return;
    }
    open(my $out, '>', $path) or die "Could not open $path for writing: $!";
    print $out $content;
    close($out);
    print "  Created $path.\n";
}
