#! /bin/env ruby

require 'fileutils'

# Recursively copies the contents of a source directory to a target directory, 
# overwriting existing files in the target directory if they already exist.
#
# @param source [String] The path to the source directory to copy from.
# @param target [String] The path to the target directory to copy to.
# @return [Boolean] Returns `true` if the operation completes successfully, 
#   or `false` if the source directory does not exist.
#
# @example
#   recursive_copy_with_overwrite('/path/to/source', '/path/to/target')
#   # Copies all files and subdirectories from '/path/to/source' to '/path/to/target',
#   # overwriting files in the target directory if they already exist.
#
# Notes:
# - If the source directory does not exist, the method will print an error message
#   and return `false`.
# - Existing files in the target directory will be overwritten, and a message will
#   be printed indicating the file being overwritten.
# - New files and directories will be created in the target directory as needed.
def copy_dir(source, target)
  unless Dir.exist?(source)
    puts "错误：源目录 #{source} 不存在"
    return false
  end

  Dir.glob(File.join(source, '**', '*')).each do |src_path|
    next if File.directory?(src_path) && src_path == source
    
    relative_path = src_path.sub(/^#{Regexp.escape(source)}\/?/, '')
    dest_path = File.join(target, relative_path)

    if File.directory?(src_path)
      FileUtils.mkdir_p(dest_path) unless Dir.exist?(dest_path)
    else
      FileUtils.mkdir_p(File.dirname(dest_path)) unless Dir.exist?(File.dirname(dest_path))
      
      if File.exist?(dest_path)
        puts "覆盖文件: #{dest_path}"
        FileUtils.rm(dest_path)
      else
        puts "复制文件: #{src_path} -> #{dest_path}"
      end
      
      FileUtils.cp(src_path, dest_path)
    end
  end

  puts "操作完成！已递归复制 #{source} 到 #{target}"
  true
end


if ARGV.size != 2
    puts "使用方法: ruby recursive_copy.rb <源目录> <目标目录>"
    exit(1)
  end
  
  source_dir = ARGV[0]
  target_dir = ARGV[1]
  copy_dir(source_dir, target_dir)