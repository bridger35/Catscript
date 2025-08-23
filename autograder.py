#!/usr/bin/env python3
#################################################################
# autograder.py
#################################################################

# std libs
import argparse
import os
import shutil
import subprocess
import re
import json
import urllib3.util
import datetime

# customize per class
CLASS = "csci-468"
ASSIGNMENTS = ["all", "StudentInfoTest", "ProjectCheckpoint1", "ProjectCheckpoint2", "ProjectCheckpoint3",
               "ProjectCheckpoint4", "ProjectCheckpoint5", "ProjectCheckpoint6", "Capstone"]

# common
STUDENT_ORG = "msu-student-repos"
MSU_ORG = "msu"

def find_all_matches(pattern, string):
    pat = re.compile(pattern)
    pos = 0
    out = []
    while m := pat.search(string, pos):
        pos = m.end()
        out.append(m[0])
    return out


def exec_process(shell_cmd):
    if verbose:
        join = " ".join(shell_cmd)
        log(join)
    try:
        allowed_keys = ['PWD', 'PATH']
        clean_env = {k: os.environ[k] for k in allowed_keys if k in os.environ}
        result = subprocess.run(shell_cmd, text=True, capture_output=True, timeout=60, env=clean_env)
    except Exception as ex:
        result = ex
    if verbose:
        log(result.stdout)
    return result


def log(msg):
    print(str(datetime.datetime.now()) + ': ' + msg)


def git(*args):
    github = github_api()
    gh_token = os.environ['GITHUB_TOKEN']
    gh_username = github.get_user().login

    git_arr = ['git', "-c",
               "credential.helper='!f() { sleep 1; echo \"username=" + gh_username + "\"; echo \"password=" + gh_token + "\"; }; f'"]
    git_arr.extend(args)
    process_output = exec_process(git_arr)
    if verbose:
        log(process_output.stdout)
    return process_output


def maven_test(test_pattern, directory):
    maven_result = exec_process(
        ['mvn', 'test', '-B', '-f', directory, '--fail-at-end', '-Dtest=*' + test_pattern + '*',
         '-Dsurefire.failIfNoSpecifiedTests=false'])
    out = maven_result.stdout
    lines = out.split("\n")
    last_result = None
    error_lines = []
    for line in lines:
        if line.find("Tests run:") != -1:
            last_result = line
        if line.find("[ERROR] ") != -1:
            error_lines.append("    " + line[8:] + "\n")

    result = {"test": test_pattern, "run": 0, "grade": 0, "failed": 0, "errors": 0, "skipped": 0,
              "build_error": False}

    if last_result:
        nums = find_all_matches(r'[0-9]+', last_result)
        tests_run, tests_failed, tests_errors, tests_skipped = map(int, nums)
        raw = (tests_run - (tests_failed + tests_errors + tests_skipped)) / max(tests_run, 1)
        adjusted = (.5 + .5 * raw) * 100.0
        result["grade"] = float('{0:.2f}'.format(adjusted))
        result["run"] = tests_run
        result["failed"] = tests_failed
        result["errors"] = tests_errors
        result["skipped"] = tests_skipped
    else:
        result["build_error"] = True
        result["errors"] = 1

    result['error_lines'] = error_lines
    result['logs'] = out
    return result


# lazy init github
def github_api():
    try:
        import github
    except ImportError:
        log("You need to install the github client: pip install PyGithub\n")
        exit(-1)

    access_token = os.environ.get("GITHUB_TOKEN", None)

    if access_token is None:
        log("You must set a GITHUB_TOKEN environment variable")
        exit(-1)
    auth = github.Auth.Token(access_token)
    return github.Github(auth=auth)


def repos(args):
    if args.clean and os.path.exists('repos/'):
        log('Removing cloned repos...')
        shutil.rmtree('repos/')

    if args.clone:
        log('Cloning repos...')
    elif args.update:
        log('Updating repos...')
    else:
        return

    if not os.path.exists("repos/"):
        os.mkdir("repos/")

    for profile_url in get_githib_profiles():
        student_acct = get_student_acct(profile_url)

        student_dir = f'repos/{student_acct}'
        if os.path.exists(student_dir):
            if args.update:
                log("Updating " + student_dir)
                git('-C', student_dir, 'pull')
            else:
                if args.clone:
                    log(f'skipping {student_acct!r}, repo already cloned')
            continue

        student_repo = get_student_repo(student_acct)
        repo_url = f'git@github.com:{STUDENT_ORG}/{student_repo}'
        if args.clone:
            log("Cloning " + repo_url)
            git("clone", repo_url, f'repos/{student_acct}')

    log('Done')

def sync(args):

    if not os.path.exists("repos/"):
        log("No /repos directory!")
        return

    path = args.path

    for profile_url in get_githib_profiles():
        student_acct = get_student_acct(profile_url)

        student_dir = f'repos/{student_acct}'
        if os.path.exists(student_dir):
                log("Updating " + student_dir)
                git('-C', student_dir, 'pull')
                destination = student_dir + "/" + path
                shutil.copytree(path, destination, dirs_exist_ok=True)
                git('-C', student_dir, "add", path)
                git('-C', student_dir, "commit", "-m", "Instructor Update")
                git('-C', student_dir, "push")
        else:
            log(f'skipping {student_acct!r} no repo found')

    log('Done')


def get_githib_profiles():
    with open('profiles.txt') as f:
        rows = f.read().split('\n')
    return rows


def get_student_info_from(path):
    if not os.path.exists(path):
        return {"first_name": "<unknown>", "last_name": "<unknown>", "net_id": "<unknown>", "email": "<unknown>"}
    with open(path) as f:
        return json.load(f)


def grade(args):
    results = []

    log("Grading")
    for profile_url in get_githib_profiles():
        print(".", end='', flush=True)
        student_acct = get_student_acct(profile_url)
        student_info = get_student_info_from(f'repos/{student_acct}/meta/student.json')
        student_info['account'] = student_acct

        if args.filter:
            if (args.filter.lower() not in student_info["first_name"].lower()
                    and args.filter.lower() not in student_info["last_name"].lower()):
                continue

        if not os.path.exists(f'repos/{student_acct}'):
            log(f"skipping {student_acct!r}, directory doesn't exist")
            continue

        student_dir = f'repos/{student_acct}'
        git('-C', student_dir, 'pull')

        if args.date:
            date_result = git('-C', student_dir, 'rev-list', 'HEAD', '-n1', '--before=' + args.date, "main")
            rev_at_date = date_result.stdout.rstrip()
            if not rev_at_date:
                log(f"No rev found in " + student_dir + " for date " + args.date)
                continue
            else:
                git('-C', student_dir, 'checkout', rev_at_date)

        try:
            result = maven_test(args.assignment, f'repos/{student_acct}')
            results.append({
                "result": result,
                "student_info": student_info
            })
        finally:
            if args.date:
                git('-C', student_dir, 'checkout', 'main')

    print("")
    print("github, first, last, email, id, grade, run, failed, errors, skipped, build_error")
    for result in results:
        print(result["student_info"]["account"] +
              ", " + result["student_info"]["first_name"] +
              ", " + result["student_info"]["last_name"] +
              ", " + result["student_info"]["email"] +
              ", " + result["student_info"]["net_id"] +
              ", " + str(result["result"]["grade"]) +
              ", " + str(result["result"]["failed"]) +
              ", " + str(result["result"]["errors"]) +
              ", " + str(result["result"]["skipped"]) +
              ", " + str(result["result"]["build_error"]))


def run(args):
    if args.assignment == "all":
        actual_assignments = [x for x in ASSIGNMENTS if x != 'all']
    else:
        actual_assignments = [args.assignment]

    for assignment in actual_assignments:
        result = maven_test(assignment, ".")
        if result["build_error"]:
            result_display = " (Build Error!)` "
        else:
            result_display = (" (run:" + str(result["run"]) + ", failed:" + str(result["failed"]) +
                              ", errors:" + str(result["errors"]) + ", skipped:" + str(result["skipped"]) + ")")
        print("* `" + assignment + ": " + str(result['grade']) + "%" + result_display + "`")
        if len(result["error_lines"]) != 0:
            print("  ```console")
            print("".join(result["error_lines"][:30]))
            if len(result["error_lines"]) > 30:
                print("  redacted see logs...")
            print("  ```\n")
        if args.logs:
            with open(assignment + ".log", "w") as f:
                f.write(result['logs'])


def init(args):
    github = github_api()
    student_repo_org = github.get_organization(STUDENT_ORG)
    msu_org = github.get_organization(MSU_ORG)
    for profile_url in get_githib_profiles():
        student_acct = get_student_acct(profile_url)
        if student_acct is None:
            continue
        student_repo_name = get_student_repo(student_acct)

        try:
            repo = student_repo_org.get_repo(student_repo_name)
            log("Repo already exists https://github.com/" + repo.full_name)
        except:
            log("Creating repo for " + student_repo_name)
            template_repo = msu_org.get_repo(f"{CLASS}-template")
            repo = student_repo_org.create_repo_from_template(student_repo_name, template_repo,
                                                              include_all_branches=False, private=True)
            repo.add_to_collaborators(student_acct, "Write")


def get_student_repo(student_acct):
    student_repo_name = f"{CLASS}-{student_acct}"
    return student_repo_name


def get_student_acct(profile_url):
    path = urllib3.util.parse_url(profile_url).path
    if path is not None and len(path.split("/")) > 1:
        student_acct = path.split("/")[1]
        return student_acct
    else:
        log("No path for url: " + profile_url)
        return None


if __name__ == "__main__":

    parser = argparse.ArgumentParser("autograder", description="the autograder for 366")

    commands = parser.add_subparsers(title="subcommands", dest="command", required=True)
    parser.add_argument("-v", default=False, action='store_true', dest="verbose", help='print verbose output')

    # init - initialize repos
    parser_init = commands.add_parser("init",
                                      help='initializes student repos based on the profile urls in profiles.txt')

    # repos - clone, etc. repos
    parser_repos = commands.add_parser("repos", help='clones student repos found in profiles.txt into ./repos')
    parser_repos.add_argument("-c", "--clean", default=False, action='store_true', dest="clean",
                              help='remove cloned repos')
    parser_repos.add_argument("-l", "--clone", default=False, action='store_true', dest="clone", help='clone repos')
    parser_repos.add_argument("-u", "--update", default=False, action='store_true', dest="update", help='update repos')

    # grade - grade repos
    parser_grade = commands.add_parser("grade", help='grades student code in ./repos')
    parser_grade.add_argument("-f", "--filter", default=None, dest='filter',
                              help="filter to apply (Student first, last, id, repo url, etc.)")
    parser_grade.add_argument("-a", "--assignment", dest='assignment', required=True,
                              choices=[x for x in ASSIGNMENTS if x != 'all'],
                              help='assignment to grade')
    parser_grade.add_argument("-d", "--date", default=None, dest='date',
                              help="date to grade at")

    # run - run autograder on local repo
    parser_run = commands.add_parser("run", help='runs the autograder on the current repo')
    parser_run.add_argument("-a", "--assignment", dest='assignment', default="all", choices=ASSIGNMENTS,
                            help='assignment to grade')
    parser_run.add_argument("-l", "--logs", dest='logs', default=False, action='store_true',
                            help='Create logs for each test')

    # sync - syncs a given directory/file with students directory
    parser_run = commands.add_parser("sync", help='syncs a given directory/file with students directory')
    parser_run.add_argument("-p", "--path", dest='path', default="meta/lectures")

    parsed_args = parser.parse_args()
    verbose = parsed_args.verbose

    if parsed_args.command == "init":
        init(parsed_args)
    elif parsed_args.command == "repos":
        repos(parsed_args)
    elif parsed_args.command == "grade":
        grade(parsed_args)
    elif parsed_args.command == "run":
        run(parsed_args)
    elif parsed_args.command == "sync":
        sync(parsed_args)
    else:
        parser.print_help()
        exit(1)
