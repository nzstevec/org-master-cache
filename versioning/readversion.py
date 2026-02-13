import git
import os


class Versioning():
    def __init__(self, major, minor, patch, hash=None):
        self.major = major
        self.minor = minor
        self.patch = patch
        self.hash = hash

    def compare(self, other_version):
        return (self.major - other_version.major) * 10000 \
               + (self.minor - other_version.minor) * 100 \
               + (self.patch - other_version.patch) * 1

    def increase_patch(self, number=1, hash=None):
        return Versioning(self.major, self.minor, self.patch + number, hash)

    def increase_minor(self, number=1, hash=None):
        return Versioning(self.major, self.minor + number, self.patch, hash)

    def increase_major(self, number=1, hash=None):
        return Versioning(self.major + number, self.minor, self.patch, hash)

    def print_version(self):
        return f"{self.major}.{self.minor}.{self.patch}{'' if self.hash is None else '.' + self.hash}"

    @classmethod
    def get_from_string(cls, version):
        version = version.replace("v", "")
        arr = version.split(".")
        major = int(arr[0])
        minor = int(arr[1])
        patch = int(arr[2])
        return Versioning(major, minor, patch)


class GitInfo():

    @classmethod
    def get_repo(cls, folder):
        return git.Repo(folder)

    @classmethod
    def get_nearest_tag(cls, folder):
        repo = cls.get_repo(folder)
        tags = sorted(repo.tags, key=lambda t: t.commit.committed_datetime)
        if len(tags) == 0:
            return None
        latest_tag = tags[-1]
        return str(latest_tag)

    @classmethod
    def get_number_of_commit_since_beginning(cls, folder):
        repo = cls.get_repo(folder)
        count = repo.git.rev_list('--count', 'HEAD')
        return count

    @classmethod
    def get_number_of_commit_since_latest_tag(cls, folder):
        latest_tag = cls.get_nearest_tag(folder)
        if latest_tag is None:
            return cls.get_number_of_commit_since_beginning(folder)
        repo = cls.get_repo(folder)
        return sum(1 for x in repo.iter_commits(rev='%s..HEAD' % latest_tag))

    @classmethod
    def get_current_commit_hash(cls, folder):
        repo = cls.get_repo(folder)
        return repo.head.object.hexsha


class ReleaseManagement():
    default_major_version = 0
    default_minor_version = 0

    @classmethod
    def get_new_version(cls, folder):
        nearest_tag = GitInfo.get_nearest_tag(folder)
        number_of_commit_since_tag = GitInfo.get_number_of_commit_since_latest_tag(folder)
        current_commit_hash = GitInfo.get_current_commit_hash(folder)
        if nearest_tag is None:
            v = Versioning(cls.default_major_version, cls.default_minor_version, number_of_commit_since_tag, current_commit_hash)
            return v.print_version()
        v = Versioning.get_from_string(nearest_tag).increase_patch(number_of_commit_since_tag, current_commit_hash)
        return v.print_version()


if __name__ == '__main__':
    with open("./versioninginfo", "w") as f:
        new_version = ReleaseManagement.get_new_version(os.getcwd())
        print(new_version)
        f.write("export NEW_VERSION={}".format(new_version))
        # print(ReleaseManagement.get_new_version(os.getcwd()))
