import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

/**
 * BOJ 12100 - 2048 (Easy)
 * N x N 보드에서 최대 5번 이동시켰을 때 만들 수 있는 가장 큰 블록 값을 구한다.
 * 상/하/좌/우 4방향을 5번 고르는 모든 경우(4^5 = 1024가지)를 백트래킹(DFS)으로 완전 탐색한다.
 */
public class Main {
    static int N;   // 보드 크기
    static int max; // 지금까지 찾은 최대 블록 값

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st;

        N = Integer.parseInt(br.readLine());
        max = Integer.MIN_VALUE;
        int[][] map = new int[N][N];

        // 초기 보드 입력
        for (int i = 0; i < N; i++) {
            st = new StringTokenizer(br.readLine());
            for (int j = 0; j < N; j++) {
                map[i][j] = Integer.parseInt(st.nextToken());
            }
        }
        game(0, map);
        System.out.println(max);
    }

    /**
     * 현재 보드에서 4방향으로 각각 한 번씩 이동시킨 뒤 다음 단계로 재귀 호출한다.
     * 원본 보드(map)는 변경하지 않고, 복사본(newMap)에 이동을 적용한다.
     *
     * @param depth 지금까지 이동한 횟수
     * @param map   현재 보드 상태
     */
    private static void game(int depth, int[][] map) {
        // 5번 이동을 마쳤으면 보드의 최대값으로 정답 갱신
        if (depth == 5) {
            max = Math.max(max, getMax(map));
            return;
        }

        // 하위 호출은 newMap을 읽기만 하므로 4방향이 같은 배열을 재사용해도 안전하다
        int[][] newMap = new int[N][N];
        //위로
        copyMap(map, newMap);
        up(newMap);
        game(depth + 1, newMap);

        //아래로
        copyMap(map, newMap);
        down(newMap);
        game(depth + 1, newMap);


        //왼쪽으로
        copyMap(map, newMap);
        left(newMap);
        game(depth + 1, newMap);

        //오른쪽으로
        copyMap(map, newMap);
        right(newMap);
        game(depth + 1, newMap);
    }

    /**
     * 모든 블록을 오른쪽으로 민다. (각 행을 오른쪽 끝부터 왼쪽으로 훑음)
     * idx : 다음 블록이 놓일 위치
     * tmp : 직전에 놓인 블록 값 (합쳐질 수 있는 후보, 0이면 합칠 대상 없음)
     * 같은 값을 만나면 직전 블록(idx + 1)과 합치고 tmp를 0으로 만들어
     * 한 번의 이동에서 이미 합쳐진 블록이 다시 합쳐지지 않도록 한다.
     */
    private static void right(int[][] map) {
        for (int i = 0; i < N; i++) {
            int idx = N - 1;
            int tmp = 0;
            for (int j = N - 1; j >= 0; j--) {
                if (map[i][j] != 0) {
                    if (map[i][j] == tmp) {
                        // 직전 블록과 같은 값 → 합치기
                        map[i][idx + 1] = tmp * 2;
                        tmp = 0;
                        map[i][j] = 0;
                    } else {
                        // 다른 값 → idx 위치로 이동시키고 다음 합치기 후보로 등록
                        tmp = map[i][j];
                        map[i][j] = 0;
                        map[i][idx] = tmp;
                        idx--;
                    }
                }
            }
        }
    }

    /**
     * 모든 블록을 왼쪽으로 민다. (각 행을 왼쪽 끝부터 오른쪽으로 훑음)
     * 동작 방식은 right()와 동일하며 방향만 반대이다.
     */
    private static void left(int[][] map) {
        for (int i = 0; i < N; i++) {
            int idx = 0;
            int tmp = 0;
            for (int j = 0; j < N; j++) {
                if (map[i][j] != 0) {
                    if (map[i][j] == tmp) {
                        // 직전 블록과 같은 값 → 합치기
                        map[i][idx - 1] = tmp * 2;
                        tmp = 0;
                        map[i][j] = 0;
                    } else {
                        // 다른 값 → idx 위치로 이동시키고 다음 합치기 후보로 등록
                        tmp = map[i][j];
                        map[i][j] = 0;
                        map[i][idx] = tmp;
                        idx++;
                    }
                }
            }
        }
    }

    /**
     * 모든 블록을 아래로 민다. (각 열 i를 아래쪽 끝부터 위로 훑음)
     * 동작 방식은 right()와 동일하며 행/열만 바뀌었다.
     */
    private static void down(int[][] map) {
        for (int i = 0; i < N; i++) {
            int idx = N - 1;
            int tmp = 0;
            for (int j = N - 1; j >= 0; j--) {
                if (map[j][i] != 0) {
                    if (map[j][i] == tmp) {
                        // 직전 블록과 같은 값 → 합치기
                        map[idx + 1][i] = tmp * 2;
                        tmp = 0;
                        map[j][i] = 0;
                    } else {
                        // 다른 값 → idx 위치로 이동시키고 다음 합치기 후보로 등록
                        tmp = map[j][i];
                        map[j][i] = 0;
                        map[idx][i] = tmp;
                        idx--;
                    }
                }
            }
        }
    }

    /**
     * 모든 블록을 위로 민다. (각 열 i를 위쪽 끝부터 아래로 훑음)
     * 동작 방식은 left()와 동일하며 행/열만 바뀌었다.
     */
    private static void up(int[][] map) {
        for (int i = 0; i < N; i++) {
            int idx = 0;
            int tmp = 0;
            for (int j = 0; j < N; j++) {
                if (map[j][i] != 0) {
                    if (map[j][i] == tmp) {
                        // 직전 블록과 같은 값 → 합치기
                        map[idx - 1][i] = tmp * 2;
                        tmp = 0;
                        map[j][i] = 0;
                    } else {
                        // 다른 값 → idx 위치로 이동시키고 다음 합치기 후보로 등록
                        tmp = map[j][i];
                        map[j][i] = 0;
                        map[idx][i] = tmp;
                        idx++;
                    }
                }
            }
        }
    }

    /**
     * 보드에서 가장 큰 블록 값을 반환한다.
     */
    private static int getMax(int[][] map) {
        int tmp = 0;
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (tmp < map[i][j]) {
                    tmp = map[i][j];
                }
            }
        }
        return tmp;
    }

    /**
     * map의 내용을 newMap에 깊은 복사한다.
     */
    private static void copyMap(int[][] map, int[][] newMap) {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                newMap[i][j] = map[i][j];
            }
        }
    }
}
