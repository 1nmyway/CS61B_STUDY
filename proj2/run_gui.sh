#!/bin/bash
echo "Starting Gitlet GUI..."
cd "$(dirname "$0")"
java -cp . gitlet.SimpleGitletGUI
