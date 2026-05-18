#! /bin/env ruby

require 'fileutils'

# 递归删除目标目录下的所有 .proto 文件
def clean_proto_files(dir)
  return unless Dir.exist?(dir)
  Dir.glob(File.join(dir, '**', '*.proto')).each do |proto_file|
    puts "删除 .proto 文件: #{proto_file}"
    FileUtils.rm(proto_file)
  end
end

def copy_dir(source, target)
  unless Dir.exist?(source)
    puts "错误：源目录 #{source} 不存在"
    return false
  end

  # 确保目标目录存在
  FileUtils.mkdir_p(target) unless Dir.exist?(target)

  # 清空目标目录下的所有 .proto 文件
  clean_proto_files(target)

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